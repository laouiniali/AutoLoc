package tn.esprit.autoloc.order.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "atelier_orders")
public class Order {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 120)
    private String customerEmail;
    @Column(nullable = false, length = 20)
    private String customerType;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal total;
    @Column(nullable = false)
    private Instant createdAt;

    protected Order() { }

    public Order(String customerEmail, String customerType, BigDecimal total) {
        this.customerEmail = customerEmail;
        this.customerType = customerType;
        this.total = total;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getCustomerEmail() { return customerEmail; }
    public String getCustomerType() { return customerType; }
    public BigDecimal getTotal() { return total; }
    public Instant getCreatedAt() { return createdAt; }
    public void setTotal(BigDecimal total) { this.total = total; }
}
