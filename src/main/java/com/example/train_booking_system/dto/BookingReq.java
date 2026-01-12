package com.example.train_booking_system.dto;

import lombok.Data;

import java.util.List;

@Data
public class BookingReq {
    private Long trainId;
    private List<Long> seatIds;
    private List<Long> passengerIds;
    private String classType = "SL";
}
