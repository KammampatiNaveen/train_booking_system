package com.example.train_booking_system.dto;

import lombok.Data;

@Data
public class PaymentReq {
    private Long paymentMethodId;  // References user's saved payment method
    private Double amount;
    private String transactionId;  // Mock gateway response
    private String gateway = "RAZORPAY";
}
