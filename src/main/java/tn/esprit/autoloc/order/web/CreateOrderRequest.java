package tn.esprit.autoloc.order.web;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;

public record CreateOrderRequest(
        @NotBlank @Email String customerEmail,
        @NotBlank @Pattern(regexp = "(?i)VIP|STUDENT|EMPLOYEE|REGULAR")
        String customerType,
        @NotNull @DecimalMin("0.01") BigDecimal total) { }
