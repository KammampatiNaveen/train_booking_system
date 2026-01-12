package com.example.train_booking_system.controller;

import com.example.train_booking_system.entity.Booking;
import com.example.train_booking_system.entity.Train;
import com.example.train_booking_system.repo.BookingRepository;
import com.example.train_booking_system.service.BookingService;
import com.example.train_booking_system.service.TrainService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
//@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final TrainService trainService;
    private final BookingService bookingService;
    private final BookingRepository bookingRepo;

    public AdminController(TrainService trainService, BookingService bookingService, BookingRepository bookingRepo) {
        this.trainService = trainService;
        this.bookingService = bookingService;
        this.bookingRepo = bookingRepo;
    }

    @PostMapping("/trains")
    public ResponseEntity<Map<String, Object>> addTrain(@RequestBody Train train) {
        Train savedTrain = trainService.create(train);
        return ResponseEntity.ok(Map.of(
                "message", "Train created successfully",
                "trainId", savedTrain.getId(),
                "seatsGenerated", 100  // Auto-generated seats
        ));
    }

    @PutMapping("/bookings/{id}/approve")
    public ResponseEntity<Map<String, Object>> approve(@PathVariable Long id) {
        Booking approved = bookingService.approve(id);
        return ResponseEntity.ok(Map.of(
                "message", "Booking approved successfully",
                "pnr", approved.getPnr(),
                "status", approved.getStatus()
        ));
    }

    @PutMapping("/bookings/{id}/reject")
    public ResponseEntity<Map<String, Object>> reject(@PathVariable Long id, @RequestBody Map<String, String> request) {
        String reason = request.get("reason");
        if (reason == null || reason.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Reason is required"));
        }

        Booking rejected = bookingService.reject(id, reason);
        return ResponseEntity.ok(Map.of(
                "message", "Booking rejected",
                "pnr", rejected.getPnr(),
                "reason", reason
        ));
    }

    @GetMapping("/bookings/pending")
    public List<Booking> getPendingBookings() {
        return bookingRepo.findByStatus(Booking.BookingStatus.PENDING);
    }
}

