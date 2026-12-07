package tn.esprit.autoloc.order.strategy;

import org.springframework.stereotype.Component;

@Component
public class EmployeeDiscountPolicy implements DiscountPolicy {
    @Override public boolean supports(String customerType) {
        return "EMPLOYEE".equalsIgnoreCase(customerType);
    }
    @Override public double apply(double total) { return total * 0.70; }
}
