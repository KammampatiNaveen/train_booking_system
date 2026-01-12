package com.example.train_booking_system.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "seats")
@Data
@JsonIgnoreProperties({"train"})
public class Seat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @JoinColumn(name = "train_id")
    @JsonBackReference
    private Train train;
    private String seatNumber;
    private String classType;  // 1A,2A,3A,SL
    @Enumerated(EnumType.STRING)
    private SeatStatus status = SeatStatus.AVAILABLE;
    @Version private Long version;  // Optimistic locking

    public enum SeatStatus { AVAILABLE, HELD, BOOKED }
}
