package com.example.train_booking_system.service;

import com.example.train_booking_system.dto.SeatDto;
import com.example.train_booking_system.dto.TrainDto;
import com.example.train_booking_system.entity.Seat;
import com.example.train_booking_system.entity.Train;
import com.example.train_booking_system.repo.SeatRepository;
import com.example.train_booking_system.repo.TrainRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TrainService {

    private final TrainRepository trainRepo;
    private final SeatRepository seatRepo;

    public TrainService(TrainRepository trainRepo, SeatRepository seatRepo) {
        this.trainRepo = trainRepo;
        this.seatRepo = seatRepo;
    }

    public List<TrainDto> search(String from, String to, LocalDate date, String quota, String cls) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.plusDays(1).atStartOfDay();
        return trainRepo.findByFromStationAndToStationAndDepartureTimeBetween(from, to, start, end)
                .stream().map(train -> {
                    TrainDto dto = new TrainDto(train);
                    dto.setAvailableSeats(seatRepo.findByTrainIdAndClassTypeAndStatus(train.getId(), cls, Seat.SeatStatus.AVAILABLE).size());
                    return dto;
                }).collect(Collectors.toList());
    }

    @Transactional
    public Train create(Train train) {
        if (train.getNumber() == null || train.getFromStation() == null ||
                train.getToStation() == null || train.getDepartureTime() == null) {
            throw new IllegalArgumentException("Train number, stations, and departure time required");
        }

        Train saved = trainRepo.save(train);  // Save train FIRST
        createSeatsForTrain(saved);  // Extracted method
        return saved;
    }


    private void createSeatsForTrain(Train savedTrain) {
        List<Seat> seats = new ArrayList<>();

        // Sleeper Class (100 seats)
        for (int i = 1; i <= 100; i++) {
            Seat seat = new Seat();
            seat.setTrain(savedTrain);
            seat.setSeatNumber("S" + String.format("%03d", i));
            seat.setClassType("SL");
            seat.setStatus(Seat.SeatStatus.AVAILABLE);
            seats.add(seat);
        }

        // AC 3A (72 seats)
        for (int i = 1; i <= 72; i++) {
            Seat seat = new Seat();
            seat.setTrain(savedTrain);
            seat.setSeatNumber("3A" + String.format("%03d", i));
            seat.setClassType("3A");
            seat.setStatus(Seat.SeatStatus.AVAILABLE);
            seats.add(seat);
        }

        seatRepo.saveAll(seats);  // Batch save for better performance
    }

    public List<SeatDto> getAvailableSeats(Long trainId, String classType, String quota) {
        // Default quota = GENERAL (ignore quota filtering for demo)
        List<Seat> availableSeats = seatRepo.findByTrainIdAndClassTypeAndStatus(trainId, classType, Seat.SeatStatus.AVAILABLE);

        return availableSeats.stream()
                .map(seat -> new SeatDto(
                        seat.getId(),
                        seat.getSeatNumber(),
                        seat.getClassType(),
                        "AVAILABLE",
                        quota.equals("GENERAL") ? true : quota.equals("TATKAL") // Demo quota logic
                ))
                .collect(Collectors.toList());
    }
}
