package com.ralek.e_shop.cart;

import com.ralek.e_shop.cart.dto.AddToCartRequest;
import com.ralek.e_shop.cart.dto.CartLineResponse;
import com.ralek.e_shop.cart.dto.CartResponse;
import com.ralek.e_shop.cart.dto.UpdateCartProductRequest;
import com.ralek.e_shop.catalog.product.Product;
import com.ralek.e_shop.catalog.product.ProductRepository;
import com.ralek.e_shop.exceptions.ConflictException;
import com.ralek.e_shop.exceptions.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;


@Service
@Transactional(readOnly = true)
public class CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;

    public CartService(CartRepository cartRepository, ProductRepository productRepository) {
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
    }


    @Transactional
    public CartResponse addProductToCart(Long userId, AddToCartRequest request){

        cartRepository.createIfMissing(userId);
        cartRepository.findByIdForUpdate(userId);

        Long productId = request.productId();
        int quantity = request.quantity();

        ShoppingCart cart = cartRepository.findCartWithProductsById(userId).orElseThrow(
                () -> new ResourceNotFoundException("No cart found for user %d".formatted(userId)));

        Product p = getProductOrThrow(productId);
        int newQuantity = cart.quantityOf(productId) + quantity;

        if(newQuantity > p.getStockQuantity()){
            throw new ConflictException("Only %d in stock".formatted(p.getStockQuantity()));
        }

        cart.addCartProduct(p,quantity);

        return CartResponse.from(getCartLines(cart.getLines()));
    }

    public CartResponse getCart(Long userId){

        Optional<ShoppingCart> cart = cartRepository.findCartWithProductsById(userId);

        return cart.map(shoppingCart ->
                CartResponse.from(getCartLines(shoppingCart.getLines())))
                .orElseGet(() -> CartResponse.from(List.of()));
    }

    @Transactional
    public CartResponse updateQuantity(Long userId, Long productId, UpdateCartProductRequest request){

        cartRepository.findByIdForUpdate(userId);

        ShoppingCart cart = cartRepository.findCartWithProductsById(userId).orElseThrow(
                () -> new ResourceNotFoundException("No cart found for user %d".formatted(userId)));

        int quantity = request.quantity();

        CartProduct cp = getCartProductOrThrow(cart,productId);

        int max = cp.getProduct().getStockQuantity();

        if(quantity > max) throw new ConflictException("Currently in stock: [%d] but tried %d"
                .formatted(max, quantity));

        cart.updateQuantity(cp,quantity);

        return CartResponse.from(getCartLines(cart.getLines()));
    }

    @Transactional
    public CartResponse removeFromCart(Long userId, Long productId){

        cartRepository.findByIdForUpdate(userId);

        ShoppingCart cart = cartRepository.findCartWithProductsById(userId).orElseThrow(
                () -> new ResourceNotFoundException("No cart found for user %d".formatted(userId)));

        CartProduct cp = getCartProductOrThrow(cart,productId);

        cart.removeCartProduct(cp);

        return CartResponse.from(getCartLines(cart.getLines()));
    }

    @Transactional
    public void clearCart(Long userId){

        cartRepository.findById(userId)
                .ifPresent(ShoppingCart::clearCart);
    }

    private Product getProductOrThrow(Long productId){

        return productRepository.findByIdAndActiveTrueAndCategoryVisibleTrue(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product with id [%d] not found"
                        .formatted(productId)));
    }

    private CartProduct getCartProductOrThrow(ShoppingCart cart, Long productId){

        return cart.getLines().stream()
                .filter(cp->cp.getProduct().getId().equals(productId))
                .findFirst()
                .orElseThrow(
                        () -> new ResourceNotFoundException("Product with id [%d] not in the cart for user with id: [%d]"
                                .formatted(productId,cart.getId())));
    }

    private List<CartLineResponse> getCartLines(List<CartProduct> lines){

        return lines.stream()
                .map(CartLineResponse::from)
                .sorted(Comparator.comparing(CartLineResponse::productId))   
                .toList();
    }

}
