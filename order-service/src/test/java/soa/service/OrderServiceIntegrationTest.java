package soa.service;

import soa.config.RightsLicensingClient;
import soa.dto.*;
import soa.entity.Order;
import soa.exception.OrderException;
import soa.repository.OrderRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@SpringBootTest
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("OrderService Integration Tests (H2)")
class OrderServiceIntegrationTest {

    @Autowired private OrderService orderService;
    @Autowired private OrderRepository orderRepository;

    @MockitoBean
    private RightsLicensingClient rightsLicensingClient;

    private final LicenseResponse mockLicense = new LicenseResponse(
            55L, null, 200L, 100L, "ACTIVE",
            LocalDateTime.now(), LocalDateTime.now().plusDays(365), 0, 10
    );

    @Test
    @org.junit.jupiter.api.Order(1)
    @DisplayName("INTEGRATION POSITIVE: Create order persists as PENDING in DB")
    void create_persistsPendingOrderToDatabase() {
        OrderResponse response = orderService.create(new CreateOrderRequest(200L, null), 100L);

        assertThat(response.id()).isNotNull();
        assertThat(response.status()).isEqualTo("PENDING");
        assertThat(response.buyerId()).isEqualTo(100L);
        assertThat(orderRepository.count()).isEqualTo(1);
    }

    @Test
    @org.junit.jupiter.api.Order(2)
    @DisplayName("INTEGRATION POSITIVE: getMyOrders returns only buyer's orders")
    void getMyOrders_returnsOnlyForBuyer() {
        orderService.create(new CreateOrderRequest(200L, null), 100L);
        orderService.create(new CreateOrderRequest(201L, null), 100L);
        orderService.create(new CreateOrderRequest(202L, null), 999L);

        List<OrderResponse> myOrders = orderService.getMyOrders(100L);
        assertThat(myOrders).hasSize(2);
        assertThat(myOrders).allMatch(o -> o.buyerId().equals(100L));
    }

    @Test
    @org.junit.jupiter.api.Order(3)
    @DisplayName("INTEGRATION POSITIVE: getAllOrders returns every order")
    void getAllOrders_returnsAllOrders() {
        orderService.create(new CreateOrderRequest(200L, null), 100L);
        orderService.create(new CreateOrderRequest(201L, null), 101L);

        assertThat(orderService.getAllOrders()).hasSize(2);
    }

    @Test
    @org.junit.jupiter.api.Order(4)
    @DisplayName("INTEGRATION POSITIVE: Confirm PENDING order sets CONFIRMED with licenseId")
    void confirm_pendingOrder_setsConfirmedWithLicenseId() {
        when(rightsLicensingClient.issueLicense(any(IssueLicenseRequest.class))).thenReturn(mockLicense);

        OrderResponse created = orderService.create(new CreateOrderRequest(200L, null), 100L);
        OrderResponse confirmed = orderService.confirm(created.id(), 100L);

        assertThat(confirmed.status()).isEqualTo("CONFIRMED");
        assertThat(confirmed.licenseId()).isEqualTo(55L);

        Order dbOrder = orderRepository.findById(created.id()).orElseThrow();
        assertThat(dbOrder.getStatus()).isEqualTo("CONFIRMED");
        assertThat(dbOrder.getLicenseId()).isEqualTo(55L);
    }

    @Test
    @org.junit.jupiter.api.Order(5)
    @DisplayName("INTEGRATION NEGATIVE: Confirm by wrong buyer throws FORBIDDEN")
    void confirm_byWrongBuyer_throwsForbidden() {
        OrderResponse created = orderService.create(new CreateOrderRequest(200L, null), 100L);

        assertThatThrownBy(() -> orderService.confirm(created.id(), 999L))
                .isInstanceOf(OrderException.class)
                .hasMessageContaining("You can only confirm your own orders");
    }

    @Test
    @org.junit.jupiter.api.Order(6)
    @DisplayName("INTEGRATION NEGATIVE: Confirm already CONFIRMED order throws BAD_REQUEST")
    void confirm_alreadyConfirmed_throwsBadRequest() {
        when(rightsLicensingClient.issueLicense(any())).thenReturn(mockLicense);
        OrderResponse created = orderService.create(new CreateOrderRequest(200L, null), 100L);
        orderService.confirm(created.id(), 100L);

        assertThatThrownBy(() -> orderService.confirm(created.id(), 100L))
                .isInstanceOf(OrderException.class)
                .hasMessageContaining("Order cannot be confirmed");
    }

    @Test
    @org.junit.jupiter.api.Order(7)
    @DisplayName("INTEGRATION POSITIVE: Cancel PENDING order sets CANCELLED in DB")
    void cancel_pendingOrder_setsCancelledInDatabase() {
        OrderResponse created = orderService.create(new CreateOrderRequest(200L, null), 100L);
        orderService.cancel(created.id(), 100L);

        Order dbOrder = orderRepository.findById(created.id()).orElseThrow();
        assertThat(dbOrder.getStatus()).isEqualTo("CANCELLED");
    }

    @Test
    @org.junit.jupiter.api.Order(8)
    @DisplayName("INTEGRATION NEGATIVE: Cancel CONFIRMED order throws BAD_REQUEST")
    void cancel_confirmedOrder_throwsBadRequest() {
        when(rightsLicensingClient.issueLicense(any())).thenReturn(mockLicense);
        OrderResponse created = orderService.create(new CreateOrderRequest(200L, null), 100L);
        orderService.confirm(created.id(), 100L);

        assertThatThrownBy(() -> orderService.cancel(created.id(), 100L))
                .isInstanceOf(OrderException.class)
                .hasMessageContaining("Only PENDING orders can be cancelled");
    }

    @Test
    @org.junit.jupiter.api.Order(9)
    @DisplayName("INTEGRATION NEGATIVE: Cancel by wrong buyer throws FORBIDDEN")
    void cancel_byWrongBuyer_throwsForbidden() {
        OrderResponse created = orderService.create(new CreateOrderRequest(200L, null), 100L);

        assertThatThrownBy(() -> orderService.cancel(created.id(), 999L))
                .isInstanceOf(OrderException.class)
                .hasMessageContaining("You can only cancel your own orders");
    }

    @Test
    @org.junit.jupiter.api.Order(10)
    @DisplayName("INTEGRATION NEGATIVE: Cancel non-existent order throws NOT_FOUND")
    void cancel_nonExistentOrder_throwsNotFoundException() {
        assertThatThrownBy(() -> orderService.cancel(99999L, 100L))
                .isInstanceOf(OrderException.class)
                .hasMessageContaining("Order not found");
    }
}
