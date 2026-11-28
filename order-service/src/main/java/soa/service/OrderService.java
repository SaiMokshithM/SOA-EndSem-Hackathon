package soa.service;

import soa.config.RightsLicensingClient;
import soa.dto.CreateOrderRequest;
import soa.dto.IssueLicenseRequest;
import soa.dto.LicenseResponse;
import soa.dto.OrderResponse;
import soa.entity.Order;
import soa.exception.OrderException;
import soa.repository.OrderRepository;
import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class OrderService {

    private final OrderRepository       orderRepository;
    private final RightsLicensingClient rightsLicensingClient;

    public OrderService(OrderRepository orderRepository,
                        RightsLicensingClient rightsLicensingClient) {
        this.orderRepository       = orderRepository;
        this.rightsLicensingClient = rightsLicensingClient;
    }

    /** BUYER creates a PENDING order. */
    public OrderResponse create(CreateOrderRequest req, Long buyerId) {
        Order order = new Order();
        order.setBuyerId(buyerId);
        order.setAssetId(req.assetId());
        order.setRightsTermsId(req.rightsTermsId()); // null = use defaults
        order.setStatus("PENDING");
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        return toResponse(orderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrders(Long buyerId) {
        return orderRepository.findByBuyerId(buyerId).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll().stream().map(this::toResponse).toList();
    }

    /**
     * BUYER confirms payment.
     * Calls rights-licensing-service via Feign to issue a digital license.
     * On success → CONFIRMED + licenseId stored.
     * On failure → FAILED.
     */
    public OrderResponse confirm(Long orderId, Long buyerId) {
        Order order = findOrThrow(orderId);

        if (!order.getBuyerId().equals(buyerId)) {
            throw new OrderException("You can only confirm your own orders", HttpStatus.FORBIDDEN);
        }
        if (!"PENDING".equals(order.getStatus()) && !"FAILED".equals(order.getStatus())) {
            throw new OrderException(
                    "Order cannot be confirmed — current status: " + order.getStatus(),
                    HttpStatus.BAD_REQUEST);
        }

        try {
            LicenseResponse license = rightsLicensingClient.issueLicense(
                    new IssueLicenseRequest(order.getAssetId(), order.getBuyerId(), order.getRightsTermsId()));
            order.setLicenseId(license.id());
            order.setStatus("CONFIRMED");
        } catch (FeignException e) {
            order.setStatus("FAILED");
            order.setUpdatedAt(LocalDateTime.now());
            orderRepository.save(order);
            throw new OrderException(
                    "License issuance failed: " + e.getMessage(),
                    HttpStatus.BAD_GATEWAY);
        }

        order.setUpdatedAt(LocalDateTime.now());
        return toResponse(orderRepository.save(order));
    }

    /** BUYER cancels their own PENDING order. */
    public void cancel(Long orderId, Long buyerId) {
        Order order = findOrThrow(orderId);
        if (!order.getBuyerId().equals(buyerId)) {
            throw new OrderException("You can only cancel your own orders", HttpStatus.FORBIDDEN);
        }
        if (!"PENDING".equals(order.getStatus())) {
            throw new OrderException(
                    "Only PENDING orders can be cancelled — current status: " + order.getStatus(),
                    HttpStatus.BAD_REQUEST);
        }
        order.setStatus("CANCELLED");
        order.setUpdatedAt(LocalDateTime.now());
        orderRepository.save(order);
    }

    // ── helpers ───────────────────────────────────────────────────────────────
    private Order findOrThrow(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new OrderException("Order not found: " + id, HttpStatus.NOT_FOUND));
    }

    private OrderResponse toResponse(Order o) {
        return new OrderResponse(o.getId(), o.getBuyerId(), o.getAssetId(),
                o.getRightsTermsId(), o.getAmount(), o.getStatus(), o.getLicenseId(),
                o.getCreatedAt(), o.getUpdatedAt());
    }
}
