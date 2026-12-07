package com.ralek.e_shop.order;


import com.ralek.e_shop.cart.CartProduct;
import com.ralek.e_shop.cart.CartRepository;
import com.ralek.e_shop.cart.ShoppingCart;
import com.ralek.e_shop.catalog.product.Product;
import com.ralek.e_shop.catalog.product.ProductRepository;
import com.ralek.e_shop.common.PageResponse;
import com.ralek.e_shop.exceptions.ConflictException;
import com.ralek.e_shop.exceptions.ResourceNotFoundException;
import com.ralek.e_shop.order.dto.UserOrderResponse;
import com.ralek.e_shop.payment.FakePayment;
import com.ralek.e_shop.user.ShopUser;
import com.ralek.e_shop.user.ShopUserRepository;
import com.ralek.e_shop.user.UserAddress;
import com.ralek.e_shop.user.UserAddressRepository;

import com.ralek.e_shop.order.dto.OrderSummaryResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class UserOrderService {

    private final UserOrderRepository userOrderRepository;
    private final ShopUserRepository shopUserRepository;
    private final CartRepository cartRepository;
    private final UserAddressRepository userAddressRepository;
    private final ProductRepository productRepository;
    private final FakePayment payment;

    public UserOrderService(UserOrderRepository userOrderRepository, ShopUserRepository shopUserRepository,
                            CartRepository cartRepository, UserAddressRepository userAddressRepository,
                            ProductRepository productRepository, FakePayment payment) {
        this.userOrderRepository = userOrderRepository;
        this.shopUserRepository = shopUserRepository;
        this.cartRepository = cartRepository;
        this.userAddressRepository = userAddressRepository;
        this.productRepository = productRepository;
        this.payment = payment;
    }

    public PageResponse<OrderSummaryResponse> getMyOrders(Long userId, Pageable pageable){

        return PageResponse.from(userOrderRepository
                .findAllByShopUserIdOrderByCreatedAtDesc(userId, pageable)
                .map(OrderSummaryResponse::from));
    }

    public UserOrderResponse getMyOrder(Long orderId, Long userId){

        UserOrder order = userOrderRepository.findOrderByIdAndUserIdWithLines(orderId,userId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        return UserOrderResponse.from(order);
    }

    @Transactional
    public UserOrderResponse pay(Long orderId, Long userId){

        UserOrder order = userOrderRepository.findByIdAndShopUserIdForUpdate(orderId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        order.requireStatus(OrderStatus.PENDING_PAYMENT);

        if(order.getReservationExpiresAt().isBefore(Instant.now())){
            throw new ConflictException("Your reservation has expired. Please place the order again.");
        }

        if(!payment.charge(order.getTotalAmount(), order.getCurrency())){
            throw new ConflictException("Payment was declined. Please try again.");
        }

        order.markPaid();
        return UserOrderResponse.from(order);
    }

    @Transactional
    public UserOrderResponse checkout(Long userId, Long addressId){

        cartRepository.findByIdForUpdate(userId)
                .orElseThrow(() -> new ConflictException("Cart is empty"));

        List<Long> ids = cartRepository.findProductIds(userId);
        if(ids.isEmpty()) throw new ConflictException("Cart is empty");

        productRepository.findAllByIdForUpdate(ids);

        ShoppingCart cart = getCartOrThrow(userId);
        if(cart.getLines().isEmpty()) throw new ConflictException("Cart is empty");

        UserAddress address = getAddressOrThrow(addressId, userId);
        ShopUser user = shopUserRepository.getReferenceById(userId);

        UserOrder order = new UserOrder(user, Instant.now().plus(15,ChronoUnit.MINUTES),
                getShippingAddr(address));

        var list = cart.getLines();

        List<String> unavailable = list.stream()
                .filter(cp -> !cp.getProduct().isActive() || !cp.getProduct().getCategory().isVisible())
                .map(cp -> cp.getProduct().getName())
                .toList();

        if(!unavailable.isEmpty()) throw new ConflictException(
                "No longer available: %s. Please remove it from your cart.".formatted(String.join(", ", unavailable)));

        List<String> lowStock = list.stream()
                .filter(cp -> cp.getQuantity() > cp.getProduct().getStockQuantity())
                .map(cp -> "%s (only %d left)".formatted(cp.getProduct().getName(), cp.getProduct().getStockQuantity()))
                .toList();

        if(!lowStock.isEmpty()) throw new ConflictException(
                "Not enough in stock: %s".formatted(String.join(", ", lowStock)));

        for(CartProduct cp : cart.getLines()){

            int quantity = cp.getQuantity();
            Product p = cp.getProduct();
            order.addLine(p,quantity);
            p.decreaseStock(quantity);
        }

        userOrderRepository.saveAndFlush(order);
        cart.clearCart();
        return UserOrderResponse.from(order);
    }

    @Transactional
    public UserOrderResponse cancel(Long orderId, Long userId){

        userOrderRepository.findByIdAndShopUserIdForUpdate(orderId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        List<Long> ids = userOrderRepository.findProductIds(orderId);
        if(ids.isEmpty()) throw new ConflictException("Order has no products in it");

        productRepository.findAllByIdForUpdate(ids);

        UserOrder order = userOrderRepository.findOrderByIdAndUserIdWithLines(orderId,userId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found [%d] for user [%d]"
                        .formatted(orderId,userId)));

        order.cancel();
        reStock(order.getLines());

        return UserOrderResponse.from(order);
    }

    @Transactional
    @Scheduled(fixedDelay = 60_000)
    public void expired(){

        Instant instant = Instant.now();

        List<UserOrder> expiredOrders = userOrderRepository.findByStatusAndInstantForUpdate(OrderStatus.PENDING_PAYMENT,
                instant);
        if(expiredOrders.isEmpty()) return;

        List<Long> ids = expiredOrders.stream()
                .flatMap(order->order.getLines().stream())
                .map(line->line.getProduct().getId())
                .toList();

        productRepository.findAllByIdForUpdate(ids);

        var list = userOrderRepository.findByStatusAndBeforeExpiration(OrderStatus.PENDING_PAYMENT,instant);

        for(UserOrder order : list){

            order.markExpired();
            var lines = order.getLines();
            reStock(lines);
        }
    }

    private ShoppingCart getCartOrThrow(Long userId){

        return cartRepository.findCartWithProductsById(userId)
                .orElseThrow(() -> new ConflictException("Cart is empty"));
    }

    private UserAddress getAddressOrThrow(Long id, Long userId){

        return userAddressRepository.findByIdAndUserId(id,userId)
                .orElseThrow(() -> new ResourceNotFoundException("Address with id [%d] for user with id [%d] not found"
                        .formatted(id,userId)));
    }

    private ShippingAddress getShippingAddr(UserAddress addr){

        String recipientName = String.join(" ", addr.getFirstName(), addr.getLastName());
        return new ShippingAddress(recipientName,addr.getPhoneNumber(),addr.getAddressLine(), addr.getCity(),
                addr.getPostalCode(), addr.getCountry());
    }

    private void reStock(List<OrderLine> lines){

        for(OrderLine line : lines){

            line.getProduct().increaseStock(line.getQuantity());
        }
    }

}
