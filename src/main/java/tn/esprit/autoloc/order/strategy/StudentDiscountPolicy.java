package tn.esprit.autoloc.order.strategy;

import org.springframework.stereotype.Component;

@Component
public class StudentDiscountPolicy implements DiscountPolicy {
    @Override public boolean supports(String customerType) {
        return "STUDENT".equalsIgnoreCase(customerType);
    }
    @Override public double apply(double total) { return total * 0.90; }
}
