package com.example.train_booking_system.repo;

import com.example.train_booking_system.entity.PassengerDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PassengerRepository extends JpaRepository<PassengerDetails,Long> {

    List<PassengerDetails> findByUserId(Long userId);
    List<PassengerDetails> findByUserIdOrderByName(Long userId);
}
