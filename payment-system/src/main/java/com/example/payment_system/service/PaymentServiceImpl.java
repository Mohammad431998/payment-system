package com.example.payment_system.service;


import com.example.payment_system.dtos.CreatePaymentRequest;
import com.example.payment_system.dtos.PaymentResponse;
import com.example.payment_system.dtos.RefundRequest;
import com.example.payment_system.dtos.RefundResponse;
import com.example.payment_system.entities.Payment;
import com.example.payment_system.entities.Refund;
import com.example.payment_system.enums.PaymentStatus;
import com.example.payment_system.enums.RefundStatus;
import com.example.payment_system.exceptions.BusinessException;
import com.example.payment_system.exceptions.ResourceNotFoundException;
import com.example.payment_system.mapper.PaymentMapper;
import com.example.payment_system.repositories.PaymentRepository;
import com.example.payment_system.repositories.RefundRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {
    private final PaymentRepository paymentRepository;
    private final RefundRepository refundRepository;

    @Override
    @Transactional
    public PaymentResponse createPayment(CreatePaymentRequest request) {
        return paymentRepository.findByOrderId(request.getOrderId())
                .map(PaymentMapper::toResponse)
                .orElseGet(() -> {
                    Payment payment = Payment.builder()
                            .orderId(request.getOrderId())
                            .userId(request.getUserId())
                            .amount(request.getAmount())
                            .currency(request.getCurrency())
                            .paymentMethod(request.getPaymentMethod())
                            .status(PaymentStatus.PENDING)
                            .idempotencyKey(request.getIdempotencyKey())
                            .build();

                    Payment saved = paymentRepository.save(payment);
                    return PaymentMapper.toResponse(saved);
                });
    }

    @Override
    public PaymentResponse getPaymentById(Long id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + id));

        return PaymentMapper.toResponse(payment);
    }

    @Override
    public PaymentResponse getPaymentByOrderId(String orderId) {
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with orderId: " + orderId));
        return PaymentMapper.toResponse(payment);
    }

    @Override
    @Transactional
    public PaymentResponse processPayment(Long id, boolean simulateSuccess) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + id));

        if (payment.getStatus() == PaymentStatus.SUCCESS) {
            throw new BusinessException("Payment already processed successfully");
        }

        if (payment.getStatus() == PaymentStatus.REFUNDED) {
            throw new BusinessException("Refunded payment cannot be processed again");
        }

        payment.setStatus(PaymentStatus.PROCESSING);

        if (simulateSuccess) {
            payment.setStatus(PaymentStatus.SUCCESS);
            payment.setGatewayReference("GW-" + UUID.randomUUID());
            payment.setFailureReason(null);
        } else {
            payment.setStatus(PaymentStatus.FAILED);
            payment.setFailureReason("Payment failed by gateway simulation");
        }

        Payment updated = paymentRepository.save(payment);
        return PaymentMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public RefundResponse refundPayment(Long id, RefundRequest request) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + id));

        if (payment.getStatus() != PaymentStatus.SUCCESS) {
            throw new BusinessException("Only successful payments can be refunded");
        }

        if (request.getAmount().compareTo(payment.getAmount()) > 0) {
            throw new BusinessException("Refund amount cannot be greater than payment amount");
        }

        Refund refund = Refund.builder()
                .paymentId(payment.getId())
                .amount(request.getAmount())
                .status(RefundStatus.COMPLETED)
                .build();

        Refund savedRefund = refundRepository.save(refund);

        payment.setStatus(PaymentStatus.REFUNDED);
        paymentRepository.save(payment);

        return PaymentMapper.toResponse(savedRefund);
    }
}
