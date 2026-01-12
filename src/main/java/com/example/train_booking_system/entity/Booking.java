package com.example.train_booking_system.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "bookings")
@Data
public class Booking {
    @Id
    @GeneratedValue
    private Long id;
    @ManyToOne
    private User user;
    @ManyToOne
    private Train train;
    @ManyToMany
    private List<Seat> seats = new ArrayList<>();
    @ManyToOne
    private PaymentMethod payment;
    private String pnr;
    private String rejectedReason;
    @Enumerated private BookingStatus status = BookingStatus.PENDING;
    private LocalDateTime createdAt = LocalDateTime.now();

    public enum BookingStatus { PENDING, CONFIRMED, CANCELLED }
}

