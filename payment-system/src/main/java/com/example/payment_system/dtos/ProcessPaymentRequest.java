package com.example.payment_system.dtos;


import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProcessPaymentRequest {
    private boolean simulateSuccess;

    public boolean isSimulateSuccess() {
        return simulateSuccess;
    }
}
