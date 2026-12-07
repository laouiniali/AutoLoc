package tn.esprit.autoloc.order.service;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.order.domain.Order;
import tn.esprit.autoloc.order.event.OrderPlacedEvent;
import tn.esprit.autoloc.order.repository.OrderRepository;
import tn.esprit.autoloc.order.strategy.DiscountPolicy;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;

@Service
public class OrderService {
    private final List<DiscountPolicy> policies;
    private final OrderRepository repository;
    private final ApplicationEventPublisher publisher;

    public OrderService(List<DiscountPolicy> policies,
                        OrderRepository repository,
                        ApplicationEventPublisher publisher) {
        this.policies = List.copyOf(policies);
        this.repository = repository;
        this.publisher = publisher;
    }

    @Transactional
    public Order placeOrder(Order order) {
        Objects.requireNonNull(order, "La commande est obligatoire.");
        if (order.getTotal() == null || order.getTotal().signum() <= 0) {
            throw new IllegalArgumentException("Le total doit être positif.");
        }
        if (order.getCustomerEmail() == null || order.getCustomerEmail().isBlank()) {
            throw new IllegalArgumentException("L'e-mail du client est obligatoire.");
        }

        BigDecimal originalTotal = order.getTotal();
        BigDecimal discountedTotal = policies.stream()
                .filter(policy -> policy.supports(order.getCustomerType()))
                .findFirst()
                .map(policy -> BigDecimal.valueOf(
                        policy.apply(originalTotal.doubleValue())))
                .orElse(originalTotal)
                .setScale(2, RoundingMode.HALF_UP);

        order.setTotal(discountedTotal);
        Order savedOrder = repository.save(order);
        publisher.publishEvent(new OrderPlacedEvent(
                savedOrder.getId(), savedOrder.getCustomerEmail()));
        return savedOrder;
    }
}
