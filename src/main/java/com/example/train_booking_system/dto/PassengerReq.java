package com.example.train_booking_system.dto;

import lombok.Data;

@Data
public class PassengerReq {

    private String name;
    private Integer age;
    private String gender;  // MALE, FEMALE, OTHER
    private String berthPreference;
}
