package tn.esprit.autoloc.order.strategy;

public interface DiscountPolicy {
    boolean supports(String customerType);
    double apply(double total);
}
