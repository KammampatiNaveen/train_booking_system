package com.example.train_booking_system.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "payment_methods")
public class PaymentMethod {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @JoinColumn(name = "user_id") private User user;
    private String type;  // CARD, UPI
    private String details;  // cardNumber or upiId
    private boolean isDefault = false;
}
