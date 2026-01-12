package com.example.train_booking_system.controller;

import com.example.train_booking_system.dto.SeatDto;
import com.example.train_booking_system.dto.TrainDto;
import com.example.train_booking_system.service.TrainService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/auth")
public class TrainController {

    private final TrainService trainService;


    public TrainController(TrainService trainService) {
        this.trainService = trainService;
    }

    @GetMapping("/search")
    public List<TrainDto> search(@RequestParam String from, @RequestParam String to,
                                 @RequestParam @DateTimeFormat(pattern="yyyy-MM-dd") LocalDate date,
                                 @RequestParam(defaultValue="ALL") String quota,
                                 @RequestParam(defaultValue="ALL") String cls) {
        return trainService.search(from, to, date, quota, cls);
    }

    @GetMapping("/{trainId}/availability")
    public ResponseEntity<List<SeatDto>> availability(
            @PathVariable Long trainId,
            @RequestParam(defaultValue = "SL") String cls,
            @RequestParam(defaultValue = "GENERAL") String quota) {
        List<SeatDto> seats = trainService.getAvailableSeats(trainId, cls, quota);
        return ResponseEntity.ok(seats);
    }
}
