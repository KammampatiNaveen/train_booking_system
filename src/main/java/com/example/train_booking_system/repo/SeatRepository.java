package com.example.train_booking_system.repo;

import com.example.train_booking_system.entity.Seat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public interface SeatRepository extends JpaRepository<Seat, Long> {
    // FIXED: Proper method name following Spring Data JPA conventions
    List<Seat> findByTrainIdAndClassTypeAndStatus(Long trainId, String classType, Seat.SeatStatus status);

    // For booking service - get seats by train ID only
    @Query("SELECT s FROM Seat s WHERE s.train.id = :trainId")
    List<Seat> findByTrainId(@Param("trainId") Long trainId);

    // Available seats count
    @Query("SELECT COUNT(s) FROM Seat s WHERE s.train.id = :trainId AND s.status = :status")
    Long countByTrainIdAndStatus(@Param("trainId") Long trainId, @Param("status") Seat.SeatStatus status);

    List<Seat> findByIdIn(List<Long> ids);
}

