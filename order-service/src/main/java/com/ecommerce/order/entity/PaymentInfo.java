package com.ecommerce.order.entity;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Embeddable
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentInfo {
    private String paymentMethod;
    private String paymentStatus;
    private String transactionId;
    private BigDecimal amountPaid;
    private String currency;
}