package com.ecom.payment.controller;

import com.ecom.payment.dto.*;
import com.ecom.payment.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@Tag(name = "Payment Management", description = "Payment processing operations")
public class PaymentController {
    
    @Autowired
    private PaymentService paymentService;

    @PostMapping("/create-intent")
    @Operation(summary = "Create payment intent")
    public ResponseEntity<PaymentIntentResponse> createPaymentIntent(@Valid @RequestBody PaymentIntentRequest request) {
        PaymentIntentResponse response = paymentService.createPaymentIntent(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/confirm/{paymentIntentId}")
    @Operation(summary = "Confirm payment")
    public ResponseEntity<PaymentDto> confirmPayment(@PathVariable String paymentIntentId) {
        PaymentDto payment = paymentService.confirmPayment(paymentIntentId);
        return ResponseEntity.ok(payment);
    }

    @PostMapping("/cancel/{paymentIntentId}")
    @Operation(summary = "Cancel payment")
    public ResponseEntity<PaymentDto> cancelPayment(@PathVariable String paymentIntentId) {
        PaymentDto payment = paymentService.cancelPayment(paymentIntentId);
        return ResponseEntity.ok(payment);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get payment by ID")
    public ResponseEntity<PaymentDto> getPaymentById(@PathVariable Long id) {
        PaymentDto payment = paymentService.getPaymentById(id);
        return ResponseEntity.ok(payment);
    }

    @GetMapping("/intent/{paymentIntentId}")
    @Operation(summary = "Get payment by payment intent ID")
    public ResponseEntity<PaymentDto> getPaymentByPaymentIntentId(@PathVariable String paymentIntentId) {
        PaymentDto payment = paymentService.getPaymentByPaymentIntentId(paymentIntentId);
        return ResponseEntity.ok(payment);
    }

    @GetMapping("/order/{orderId}")
    @Operation(summary = "Get payments by order ID")
    public ResponseEntity<List<PaymentDto>> getPaymentsByOrderId(@PathVariable Long orderId) {
        List<PaymentDto> payments = paymentService.getPaymentsByOrderId(orderId);
        return ResponseEntity.ok(payments);
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get payments by user ID")
    public ResponseEntity<List<PaymentDto>> getPaymentsByUserId(@PathVariable Long userId) {
        List<PaymentDto> payments = paymentService.getPaymentsByUserId(userId);
        return ResponseEntity.ok(payments);
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "Update payment status")
    public ResponseEntity<PaymentDto> updatePaymentStatus(
            @PathVariable Long id,
            @RequestParam Payment.PaymentStatus status) {
        PaymentDto payment = paymentService.updatePaymentStatus(id, status);
        return ResponseEntity.ok(payment);
    }
}
