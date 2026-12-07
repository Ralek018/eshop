package com.ralek.e_shop.order;

import com.ralek.e_shop.common.PageResponse;
import com.ralek.e_shop.order.dto.CheckoutRequest;
import com.ralek.e_shop.order.dto.OrderSummaryResponse;
import com.ralek.e_shop.order.dto.UserOrderResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user/orders")
public class OrderController {

    private final UserOrderService userOrderService;

    public OrderController(UserOrderService userOrderService) {
        this.userOrderService = userOrderService;
    }

    @GetMapping
    public PageResponse<OrderSummaryResponse> getMyOrders(@AuthenticationPrincipal Jwt jwt,
                                                          @PageableDefault(size = 10) Pageable pageable) {
        return userOrderService.getMyOrders(userId(jwt), pageable);
    }

    @GetMapping("/{orderId}")
    public UserOrderResponse getMyOrder(@AuthenticationPrincipal Jwt jwt, @PathVariable Long orderId) {
        return userOrderService.getMyOrder(orderId, userId(jwt));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserOrderResponse checkout(@AuthenticationPrincipal Jwt jwt,
                                      @Valid @RequestBody CheckoutRequest request) {
        return userOrderService.checkout(userId(jwt), request.addressId());
    }

    @PostMapping("/{orderId}/pay")
    public UserOrderResponse pay(@AuthenticationPrincipal Jwt jwt, @PathVariable Long orderId) {
        return userOrderService.pay(orderId, userId(jwt));
    }

    @PostMapping("/{orderId}/cancel")
    public UserOrderResponse cancel(@AuthenticationPrincipal Jwt jwt, @PathVariable Long orderId) {
        return userOrderService.cancel(orderId, userId(jwt));
    }

    private static Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}