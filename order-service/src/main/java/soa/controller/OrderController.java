package soa.controller;

import soa.dto.CreateOrderRequest;
import soa.dto.OrderResponse;
import soa.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /** BUYER places a new order (PENDING). */
    @PostMapping
    @PreAuthorize("hasRole('BUYER')")
    public ResponseEntity<OrderResponse> create(
            @Valid @RequestBody CreateOrderRequest request, Authentication auth) {
        Long buyerId = (Long) auth.getPrincipal();
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.create(request, buyerId));
    }

    /** BUYER lists their own orders. */
    @GetMapping("/my")
    @PreAuthorize("hasRole('BUYER')")
    public ResponseEntity<List<OrderResponse>> getMyOrders(Authentication auth) {
        Long buyerId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(orderService.getMyOrders(buyerId));
    }

    /** ADMIN lists all orders across all buyers. */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<OrderResponse>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    /**
     * BUYER confirms payment for their own PENDING order.
     * This triggers a Feign call to rights-licensing-service to issue a license.
     * On success the order status becomes CONFIRMED and licenseId is populated.
     */
    @PostMapping("/{id}/confirm")
    @PreAuthorize("hasRole('BUYER')")
    public ResponseEntity<OrderResponse> confirm(@PathVariable("id") Long id, Authentication auth) {
        Long buyerId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(orderService.confirm(id, buyerId));
    }

    /** BUYER cancels their own PENDING order. */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('BUYER')")
    public ResponseEntity<Void> cancel(@PathVariable("id") Long id, Authentication auth) {
        Long buyerId = (Long) auth.getPrincipal();
        orderService.cancel(id, buyerId);
        return ResponseEntity.noContent().build();
    }
}
