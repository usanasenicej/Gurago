package com.ecom.payment.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class PaymentIntentRequest {
    @NotNull
    private Long orderId;

    @NotNull
    private Long userId;

    @DecimalMin(value = "0.0", inclusive = false)
    private BigDecimal amount;

    private String currency = "usd";

    private String description;

    // Constructors
    public PaymentIntentRequest() {}

    public PaymentIntentRequest(Long orderId, Long userId, BigDecimal amount, String description) {
        this.orderId = orderId;
        this.userId = userId;
        this.amount = amount;
        this.description = description;
    }

    // Getters and Setters
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
