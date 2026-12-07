package tn.esprit.autoloc.order.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;
import tn.esprit.autoloc.order.domain.Order;
import tn.esprit.autoloc.order.event.OrderPlacedEvent;
import tn.esprit.autoloc.order.repository.OrderRepository;
import tn.esprit.autoloc.order.strategy.DiscountPolicy;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class OrderServiceTest {
    private OrderRepository repository;
    private ApplicationEventPublisher publisher;
    private OrderService service;

    @BeforeEach
    void setUp() {
        repository = mock(OrderRepository.class);
        publisher = mock(ApplicationEventPublisher.class);
        service = new OrderService(List.of(
                policy("VIP", 0.80),
                policy("STUDENT", 0.90),
                policy("EMPLOYEE", 0.70)), repository, publisher);
    }

    private DiscountPolicy policy(String type, double factor) {
        DiscountPolicy policy = mock(DiscountPolicy.class);
        when(policy.supports(type)).thenReturn(true);
        when(policy.apply(anyDouble())).thenAnswer(invocation ->
                invocation.<Double>getArgument(0) * factor);
        return policy;
    }

    @Test
    void appliesEmployeeDiscountAndPublishesEventWithoutEmailClient() {
        Order input = new Order("student@example.com", "EMPLOYEE",
                new BigDecimal("100.00"));
        Order saved = new Order("student@example.com", "EMPLOYEE",
                new BigDecimal("70.00"));
        when(repository.save(any(Order.class))).thenReturn(saved);

        Order result = service.placeOrder(input);

        assertEquals(new BigDecimal("70.00"), result.getTotal());
        verify(repository).save(input);
        verify(publisher).publishEvent(any(OrderPlacedEvent.class));
        verifyNoMoreInteractions(repository, publisher);
    }

    @Test
    void rejectsNonPositiveTotalWithoutPersistenceOrNotification() {
        Order invalid = new Order("student@example.com", "STUDENT",
                new BigDecimal("0.00"));

        assertThrows(IllegalArgumentException.class,
                () -> service.placeOrder(invalid));
        verifyNoInteractions(repository, publisher);
    }
}
