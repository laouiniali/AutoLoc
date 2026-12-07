package tn.esprit.autoloc.order.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.order.domain.Order;

public interface OrderRepository extends JpaRepository<Order, Long> { }
