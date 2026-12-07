package tn.esprit.autoloc.order.strategy;

import org.springframework.stereotype.Component;

@Component
public class VipDiscountPolicy implements DiscountPolicy {
    @Override public boolean supports(String customerType) {
        return "VIP".equalsIgnoreCase(customerType);
    }
    @Override public double apply(double total) { return total * 0.80; }
}
