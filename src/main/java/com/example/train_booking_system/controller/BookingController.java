package com.example.train_booking_system.controller;

import com.example.train_booking_system.dto.BookingReq;
import com.example.train_booking_system.dto.PaymentReq;
import com.example.train_booking_system.entity.Booking;
import com.example.train_booking_system.service.BookingService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {
    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping("/create")
    public ResponseEntity<Map<String, Object>> create(@RequestBody BookingReq req, HttpServletRequest httpReq) {
        Long userId = (Long) httpReq.getAttribute("userId");
        System.out.println("User Id"+userId);
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }

        Booking booking = bookingService.createBooking(userId, req);
        return ResponseEntity.ok(Map.of(
                "message", "Booking created - Awaiting payment/approval",
                "pnr", booking.getPnr(),
                "status", booking.getStatus(),
                "bookingId", booking.getId()
        ));
    }


    @PostMapping("/{pnr}/confirm")
    public ResponseEntity<?> confirmPayment(@PathVariable String pnr, @RequestBody PaymentReq payment, HttpServletRequest httpReq) {
        Long userId = (Long) httpReq.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }
        bookingService.processPaymentAndConfirm(userId, pnr, payment);  // Mock gateway
        return ResponseEntity.ok(Map.of("message", "Confirmed"));
    }

    @DeleteMapping("/{pnr}/cancel")
    public ResponseEntity<Map<String, Object>> cancel(@PathVariable String pnr, HttpServletRequest httpReq) {
        Long userId = (Long) httpReq.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }

        Booking cancelled = bookingService.cancelBooking(userId, pnr);
        return ResponseEntity.ok(Map.of(
                "message", "Booking cancelled successfully",
                "pnr", pnr,
                "status", cancelled.getStatus()
        ));
    }
}

