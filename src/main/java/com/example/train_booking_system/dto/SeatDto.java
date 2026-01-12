package com.example.train_booking_system.dto;

import lombok.Data;

@Data
public class SeatDto {
    private Long id;
    private String seatNumber;
    private String classType;
    private String status;
    private boolean quotaEligible;

    public SeatDto(Long id, String seatNumber, String classType, String status, boolean quotaEligible) {
        this.id = id;
        this.seatNumber = seatNumber;
        this.classType = classType;
        this.status = status;
        this.quotaEligible = quotaEligible;
    }
}
