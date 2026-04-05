package com.example.payment_system.service;


import com.example.payment_system.dtos.CreatePaymentRequest;
import com.example.payment_system.dtos.PaymentResponse;
import com.example.payment_system.dtos.RefundRequest;
import com.example.payment_system.dtos.RefundResponse;

public interface PaymentService {
    PaymentResponse createPayment(CreatePaymentRequest request);
    PaymentResponse getPaymentById(Long id);
    PaymentResponse getPaymentByOrderId(String orderId);
    PaymentResponse processPayment(Long id, boolean simulateSuccess);
    RefundResponse refundPayment(Long id, RefundRequest request);
}
