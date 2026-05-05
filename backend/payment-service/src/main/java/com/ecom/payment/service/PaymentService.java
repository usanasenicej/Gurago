package com.ecom.payment.service;

import com.ecom.payment.dto.PaymentDto;
import com.ecom.payment.dto.PaymentIntentRequest;
import com.ecom.payment.dto.PaymentIntentResponse;
import com.ecom.payment.entity.Payment;
import com.ecom.payment.repository.PaymentRepository;
import com.stripe.model.PaymentIntent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class PaymentService {
    
    @Autowired
    private PaymentRepository paymentRepository;
    
    @Autowired
    private StripeService stripeService;

    public PaymentIntentResponse createPaymentIntent(PaymentIntentRequest request) {
        try {
            // Convert amount to cents for Stripe
            Long amountInCents = request.getAmount().multiply(BigDecimal.valueOf(100)).longValue();
            
            // Create payment intent in Stripe
            PaymentIntent paymentIntent = stripeService.createPaymentIntent(
                request.getOrderId(),
                request.getUserId(),
                amountInCents,
                request.getCurrency(),
                request.getDescription()
            );

            // Save payment record
            Payment payment = new Payment();
            payment.setOrderId(request.getOrderId());
            payment.setUserId(request.getUserId());
            payment.setPaymentIntentId(paymentIntent.getId());
            payment.setAmount(request.getAmount());
            payment.setCurrency(request.getCurrency());
            payment.setStatus(Payment.PaymentStatus.PENDING);
            payment.setPaymentMethod(Payment.PaymentMethod.CARD);
            payment.setStripePaymentIntentId(paymentIntent.getId());

            Payment savedPayment = paymentRepository.save(payment);

            return new PaymentIntentResponse(
                paymentIntent.getClientSecret(),
                paymentIntent.getId(),
                paymentIntent.getStatus()
            );

        } catch (Exception e) {
            throw new RuntimeException("Failed to create payment intent: " + e.getMessage());
        }
    }

    public PaymentDto confirmPayment(String paymentIntentId) {
        try {
            PaymentIntent paymentIntent = stripeService.confirmPaymentIntent(paymentIntentId);
            
            Payment payment = paymentRepository.findByPaymentIntentId(paymentIntentId)
                    .orElseThrow(() -> new RuntimeException("Payment not found"));

            payment.setStatus(Payment.PaymentStatus.SUCCEEDED);
            payment.setUpdatedAt(LocalDateTime.now());
            
            Payment savedPayment = paymentRepository.save(payment);
            return convertToDto(savedPayment);

        } catch (Exception e) {
            throw new RuntimeException("Failed to confirm payment: " + e.getMessage());
        }
    }

    public PaymentDto cancelPayment(String paymentIntentId) {
        try {
            PaymentIntent paymentIntent = stripeService.cancelPaymentIntent(paymentIntentId);
            
            Payment payment = paymentRepository.findByPaymentIntentId(paymentIntentId)
                    .orElseThrow(() -> new RuntimeException("Payment not found"));

            payment.setStatus(Payment.PaymentStatus.CANCELLED);
            payment.setUpdatedAt(LocalDateTime.now());
            
            Payment savedPayment = paymentRepository.save(payment);
            return convertToDto(savedPayment);

        } catch (Exception e) {
            throw new RuntimeException("Failed to cancel payment: " + e.getMessage());
        }
    }

    public PaymentDto getPaymentById(Long id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
        return convertToDto(payment);
    }

    public PaymentDto getPaymentByPaymentIntentId(String paymentIntentId) {
        Payment payment = paymentRepository.findByPaymentIntentId(paymentIntentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
        return convertToDto(payment);
    }

    public List<PaymentDto> getPaymentsByOrderId(Long orderId) {
        List<Payment> payments = paymentRepository.findByOrderId(orderId);
        return payments.stream().map(this::convertToDto).collect(Collectors.toList());
    }

    public List<PaymentDto> getPaymentsByUserId(Long userId) {
        List<Payment> payments = paymentRepository.findByUserId(userId);
        return payments.stream().map(this::convertToDto).collect(Collectors.toList());
    }

    public PaymentDto updatePaymentStatus(Long id, Payment.PaymentStatus status) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        payment.setStatus(status);
        payment.setUpdatedAt(LocalDateTime.now());
        
        Payment savedPayment = paymentRepository.save(payment);
        return convertToDto(savedPayment);
    }

    private PaymentDto convertToDto(Payment payment) {
        PaymentDto dto = new PaymentDto();
        dto.setId(payment.getId());
        dto.setOrderId(payment.getOrderId());
        dto.setUserId(payment.getUserId());
        dto.setPaymentIntentId(payment.getPaymentIntentId());
        dto.setAmount(payment.getAmount());
        dto.setCurrency(payment.getCurrency());
        dto.setStatus(payment.getStatus());
        dto.setPaymentMethod(payment.getPaymentMethod());
        dto.setStripeCustomerId(payment.getStripeCustomerId());
        dto.setStripePaymentIntentId(payment.getStripePaymentIntentId());
        dto.setCreatedAt(payment.getCreatedAt());
        dto.setUpdatedAt(payment.getUpdatedAt());
        return dto;
    }
}
