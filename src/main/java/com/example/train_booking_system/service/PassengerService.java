package com.example.train_booking_system.service;

import com.example.train_booking_system.dto.PassengerReq;
import com.example.train_booking_system.entity.PassengerDetails;
import com.example.train_booking_system.entity.User;
import com.example.train_booking_system.repo.PassengerRepository;
import com.example.train_booking_system.repo.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PassengerService {

    private final PassengerRepository passengerRepo;
    private final UserRepository userRepo;

    public PassengerService(PassengerRepository passengerRepo, UserRepository userRepo) {
        this.passengerRepo = passengerRepo;
        this.userRepo = userRepo;
    }

    public List<PassengerDetails> getByUserId(Long userId) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));
        return passengerRepo.findByUserId(userId);
    }

    public PassengerDetails save(Long userId, PassengerReq req) {
        // Validate user exists
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        // Validate passenger data
        validatePassenger(req);

        PassengerDetails passenger = new PassengerDetails();
        passenger.setUser(user);
        passenger.setName(req.getName());
        passenger.setAge(req.getAge());
        passenger.setGender(req.getGender());
        passenger.setBerthPreference(req.getBerthPreference() != null ?
                req.getBerthPreference() : "LOWER");

        return passengerRepo.save(passenger);
    }

    public List<PassengerDetails> getAllByUserId(Long userId) {
        return passengerRepo.findByUserIdOrderByName(userId);
    }

    public void delete(Long userId, Long passengerId) {
        PassengerDetails passenger = passengerRepo.findById(passengerId)
                .orElseThrow(() -> new RuntimeException("Passenger not found: " + passengerId));

        if (!passenger.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized - Cannot delete other user's passenger");
        }

        passengerRepo.delete(passenger);
    }

    public PassengerDetails update(Long userId, Long passengerId, PassengerReq req) {
        PassengerDetails passenger = passengerRepo.findById(passengerId)
                .orElseThrow(() -> new RuntimeException("Passenger not found: " + passengerId));

        if (!passenger.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized - Cannot update other user's passenger");
        }

        validatePassenger(req);

        passenger.setName(req.getName());
        passenger.setAge(req.getAge());
        passenger.setGender(req.getGender());
        passenger.setBerthPreference(req.getBerthPreference() != null ?
                req.getBerthPreference() : "LOWER");

        return passengerRepo.save(passenger);
    }

    private void validatePassenger(PassengerReq req) {
        if (req.getName() == null || req.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Passenger name is required");
        }
        if (req.getAge() == null || req.getAge() < 0 || req.getAge() > 150) {
            throw new IllegalArgumentException("Valid age (0-150) is required");
        }
        if (req.getGender() == null || !List.of("MALE", "FEMALE", "OTHER").contains(req.getGender())) {
            throw new IllegalArgumentException("Gender must be MALE, FEMALE, or OTHER");
        }
    }
}

