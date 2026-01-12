package com.example.train_booking_system.repo;

import com.example.train_booking_system.entity.Train;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TrainRepository extends JpaRepository<Train,Long> {

    List<Train> findByFromStationAndToStationAndDepartureTimeBetween(String from, String to, LocalDateTime start, LocalDateTime end);
}
