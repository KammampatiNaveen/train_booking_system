package com.example.train_booking_system.controller;

import com.example.train_booking_system.dto.PassengerReq;
import com.example.train_booking_system.entity.PassengerDetails;
import com.example.train_booking_system.service.PassengerService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final PassengerService passengerService;

    public UserController(PassengerService passengerService) {
        this.passengerService = passengerService;
    }

    @GetMapping("/passengers")
    public List<PassengerDetails> getPassengers(HttpServletRequest req) {
        Long userId = (Long) req.getAttribute("userId");
        return passengerService.getByUserId(userId);
    }

    @PostMapping("/passengers")
    public PassengerDetails addPassenger(@RequestBody PassengerReq req, HttpServletRequest httpReq) {
        Long userId = (Long) httpReq.getAttribute("userId");
        return passengerService.save(userId, req);
    }

}

