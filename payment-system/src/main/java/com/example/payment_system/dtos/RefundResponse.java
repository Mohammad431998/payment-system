package com.example.payment_system.dtos;


import com.example.payment_system.enums.RefundStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RefundResponse {

    private Long id;
    private Long paymentId;
    private BigDecimal amount;
    private RefundStatus status;
    private LocalDateTime createdAt;
}
