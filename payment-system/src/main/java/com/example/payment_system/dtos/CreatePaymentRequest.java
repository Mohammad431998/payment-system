package com.example.payment_system.dtos;


import com.example.payment_system.enums.PaymentMethod;
import jakarta.persistence.Column;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreatePaymentRequest {
    @NotBlank
    private String orderId;
    @NotBlank
    private String userId;
    @NotNull
    @DecimalMin(value = "0.01")
    private BigDecimal amount;
    @NotBlank
    private String currency;
    @NotNull
    private PaymentMethod paymentMethod;
    @NotBlank
    private String idempotencyKey;
    // Lombok will generate getters for all fields
}