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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("OrderService Unit Tests")
class OrderServiceTest {

    @Mock private OrderRepository orderRepository;
    @Mock private RightsLicensingClient rightsLicensingClient;
    @InjectMocks private OrderService orderService;

    private Order pendingOrder;
    private LicenseResponse mockLicense;

    private Order buildOrder(Long buyerId, Long assetId, String status) {
        Order o = new Order();
        o.setBuyerId(buyerId);
        o.setAssetId(assetId);
        o.setStatus(status);
        o.setCreatedAt(LocalDateTime.now());
        o.setUpdatedAt(LocalDateTime.now());
        return o;
    }

    @BeforeEach
    void setUp() {
        pendingOrder = buildOrder(100L, 200L, "PENDING");
        mockLicense = new LicenseResponse(55L, null, 200L, 100L, "ACTIVE",
                LocalDateTime.now(), LocalDateTime.now().plusDays(365), 0, 10);
    }

    @Test
    @DisplayName("POSITIVE: Create order returns PENDING order")
    void create_withValidRequest_returnsPendingOrder() {
        when(orderRepository.save(any(Order.class))).thenReturn(pendingOrder);

        OrderResponse response = orderService.create(new CreateOrderRequest(200L, null), 100L);

        assertThat(response.status()).isEqualTo("PENDING");
        assertThat(response.buyerId()).isEqualTo(100L);
        assertThat(response.assetId()).isEqualTo(200L);
    }

    @Test
    @DisplayName("POSITIVE: Create order with rightsTermsId stores it")
    void create_withRightsTermsId_storesRightsTermsId() {
        Order orderWithRights = buildOrder(100L, 200L, "PENDING");
        orderWithRights.setRightsTermsId(5L);
        when(orderRepository.save(any(Order.class))).thenReturn(orderWithRights);

        OrderResponse response = orderService.create(new CreateOrderRequest(200L, 5L), 100L);
        assertThat(response.rightsTermsId()).isEqualTo(5L);
    }

    @Test
    @DisplayName("POSITIVE: getMyOrders returns only buyer's orders")
    void getMyOrders_returnsBuyerOrders() {
        when(orderRepository.findByBuyerId(100L)).thenReturn(List.of(pendingOrder));

        List<OrderResponse> result = orderService.getMyOrders(100L);
        assertThat(result).hasSize(1);
        assertThat(result.get(0).buyerId()).isEqualTo(100L);
    }

    @Test
    @DisplayName("POSITIVE: getMyOrders returns empty when no orders")
    void getMyOrders_noOrders_returnsEmpty() {
        when(orderRepository.findByBuyerId(999L)).thenReturn(List.of());
        assertThat(orderService.getMyOrders(999L)).isEmpty();
    }

    @Test
    @DisplayName("POSITIVE: getAllOrders returns all orders")
    void getAllOrders_returnsAllOrders() {
        when(orderRepository.findAll()).thenReturn(List.of(pendingOrder, buildOrder(101L, 201L, "CONFIRMED")));
        assertThat(orderService.getAllOrders()).hasSize(2);
    }

    @Test
    @DisplayName("POSITIVE: Confirm PENDING order issues license and sets CONFIRMED")
    void confirm_withPendingOrder_returnsConfirmedStatus() {
        Order confirmedOrder = buildOrder(100L, 200L, "CONFIRMED");
        confirmedOrder.setLicenseId(55L);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(pendingOrder));
        when(rightsLicensingClient.issueLicense(any(IssueLicenseRequest.class))).thenReturn(mockLicense);
        when(orderRepository.save(any(Order.class))).thenReturn(confirmedOrder);

        OrderResponse response = orderService.confirm(1L, 100L);
        assertThat(response.status()).isEqualTo("CONFIRMED");
        assertThat(response.licenseId()).isEqualTo(55L);
    }

    @Test
    @DisplayName("NEGATIVE: Confirm another buyer's order throws FORBIDDEN")
    void confirm_byWrongBuyer_throwsForbiddenException() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(pendingOrder));

        assertThatThrownBy(() -> orderService.confirm(1L, 999L))
                .isInstanceOf(OrderException.class)
                .hasMessageContaining("You can only confirm your own orders");
        verify(rightsLicensingClient, never()).issueLicense(any());
    }

    @Test
    @DisplayName("NEGATIVE: Confirm already CONFIRMED order throws BAD_REQUEST")
    void confirm_alreadyConfirmedOrder_throwsBadRequest() {
        pendingOrder.setStatus("CONFIRMED");
        when(orderRepository.findById(1L)).thenReturn(Optional.of(pendingOrder));

        assertThatThrownBy(() -> orderService.confirm(1L, 100L))
                .isInstanceOf(OrderException.class)
                .hasMessageContaining("Order cannot be confirmed");
    }

    @Test
    @DisplayName("NEGATIVE: Confirm CANCELLED order throws BAD_REQUEST")
    void confirm_cancelledOrder_throwsBadRequest() {
        pendingOrder.setStatus("CANCELLED");
        when(orderRepository.findById(1L)).thenReturn(Optional.of(pendingOrder));

        assertThatThrownBy(() -> orderService.confirm(1L, 100L))
                .isInstanceOf(OrderException.class)
                .hasMessageContaining("Order cannot be confirmed");
    }

    @Test
    @DisplayName("NEGATIVE: Confirm non-existent order throws NOT_FOUND")
    void confirm_nonExistentOrder_throwsNotFoundException() {
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.confirm(999L, 100L))
                .isInstanceOf(OrderException.class)
                .hasMessageContaining("Order not found");
    }

    @Test
    @DisplayName("NEGATIVE: Confirm when Feign fails sets order to FAILED")
    void confirm_whenFeignFails_setsStatusToFailed() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(pendingOrder));
        FeignException feignEx = mock(FeignException.class);
        when(feignEx.getMessage()).thenReturn("Service unavailable");
        when(rightsLicensingClient.issueLicense(any())).thenThrow(feignEx);
        when(orderRepository.save(any(Order.class))).thenReturn(pendingOrder);

        assertThatThrownBy(() -> orderService.confirm(1L, 100L))
                .isInstanceOf(OrderException.class)
                .hasMessageContaining("License issuance failed");
        verify(orderRepository, atLeastOnce()).save(argThat(o -> "FAILED".equals(o.getStatus())));
    }

    @Test
    @DisplayName("POSITIVE: Cancel PENDING order sets status to CANCELLED")
    void cancel_pendingOrder_setsCancelledStatus() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(pendingOrder));
        when(orderRepository.save(any(Order.class))).thenReturn(pendingOrder);

        orderService.cancel(1L, 100L);
        verify(orderRepository).save(argThat(o -> "CANCELLED".equals(o.getStatus())));
    }

    @Test
    @DisplayName("NEGATIVE: Cancel another buyer's order throws FORBIDDEN")
    void cancel_byWrongBuyer_throwsForbiddenException() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(pendingOrder));

        assertThatThrownBy(() -> orderService.cancel(1L, 999L))
                .isInstanceOf(OrderException.class)
                .hasMessageContaining("You can only cancel your own orders");
        verify(orderRepository, never()).save(any());
    }

    @Test
    @DisplayName("NEGATIVE: Cancel CONFIRMED order throws BAD_REQUEST")
    void cancel_confirmedOrder_throwsBadRequest() {
        pendingOrder.setStatus("CONFIRMED");
        when(orderRepository.findById(1L)).thenReturn(Optional.of(pendingOrder));

        assertThatThrownBy(() -> orderService.cancel(1L, 100L))
                .isInstanceOf(OrderException.class)
                .hasMessageContaining("Only PENDING orders can be cancelled");
    }

    @Test
    @DisplayName("NEGATIVE: Cancel already CANCELLED order throws BAD_REQUEST")
    void cancel_alreadyCancelledOrder_throwsBadRequest() {
        pendingOrder.setStatus("CANCELLED");
        when(orderRepository.findById(1L)).thenReturn(Optional.of(pendingOrder));

        assertThatThrownBy(() -> orderService.cancel(1L, 100L))
                .isInstanceOf(OrderException.class)
                .hasMessageContaining("Only PENDING orders can be cancelled");
    }

    @Test
    @DisplayName("NEGATIVE: Cancel non-existent order throws NOT_FOUND")
    void cancel_nonExistentOrder_throwsNotFoundException() {
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.cancel(999L, 100L))
                .isInstanceOf(OrderException.class)
                .hasMessageContaining("Order not found");
    }
}
