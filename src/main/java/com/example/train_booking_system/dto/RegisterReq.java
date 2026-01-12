package com.example.train_booking_system.dto;

import lombok.Data;

@Data
public class RegisterReq {
    private String email, password, role;
}
