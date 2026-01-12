package com.example.train_booking_system.service;

import com.example.train_booking_system.dto.BookingReq;
import com.example.train_booking_system.dto.PaymentReq;
import com.example.train_booking_system.entity.*;
import com.example.train_booking_system.repo.*;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class BookingService {
     private final BookingRepository bookingRepo;
     private final SeatRepository seatRepo;
     private final TrainRepository trainRepo;
     private final UserRepository userRepo;
     private final SimpMessagingTemplate wsTemplate;
     private final PaymentMethodRepository paymentRepo;

    public BookingService(BookingRepository bookingRepo, SeatRepository seatRepo, TrainRepository trainRepo, UserRepository userRepo, SimpMessagingTemplate wsTemplate, PaymentMethodRepository paymentRepo) {
        this.bookingRepo = bookingRepo;
        this.seatRepo = seatRepo;
        this.trainRepo = trainRepo;
        this.userRepo = userRepo;
        this.wsTemplate = wsTemplate;
        this.paymentRepo = paymentRepo;
    }

    public Booking createBooking(Long userId, BookingReq req) {
        Train train = trainRepo.findById(req.getTrainId()).orElseThrow();
        User user = userRepo.findById(userId).orElseThrow();

        // FIXED: Use findByIdIn instead of non-existent findByTrainId
        List<Seat> seats = seatRepo.findByIdIn(req.getSeatIds());
        if (seats.size() != req.getSeatIds().size()) {
            throw new RuntimeException("Some seats not found");
        }

        // Lock seats transactionally
        for (Seat seat : seats) {
            if (!seat.getStatus().equals(Seat.SeatStatus.AVAILABLE)) {
                throw new RuntimeException("Seat " + seat.getSeatNumber() + " not available");
            }
            seat.setStatus(Seat.SeatStatus.HELD);
        }
        seatRepo.saveAll(seats);

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setTrain(train);
        booking.setSeats(seats);
        booking.setPnr("PNR" + System.currentTimeMillis() % 1000000);
        Booking saved = bookingRepo.save(booking);

        // WebSocket notification
        wsTemplate.convertAndSend("/topic/seats/" + train.getId(),
                seatRepo.findByTrainId(train.getId()));  // NOW WORKS
        return saved;
    }

    // FIXED: Now uses PaymentReq properly
    public void processPaymentAndConfirm(Long userId, String pnr, PaymentReq payment) {
        Booking booking = bookingRepo.findByPnr(pnr).orElseThrow(() ->
                new RuntimeException("Booking not found for PNR: " + pnr));

        if (!booking.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized");
        }
        if (!booking.getStatus().equals(Booking.BookingStatus.PENDING)) {
            throw new RuntimeException("Invalid status: " + booking.getStatus());
        }

        // Mock payment gateway (95% success)
        if (Math.random() > 0.05) {
            booking.setStatus(Booking.BookingStatus.CONFIRMED);
            booking.setPayment(findPaymentMethod(payment.getPaymentMethodId(), userId));
            booking.getSeats().forEach(seat -> seat.setStatus(Seat.SeatStatus.BOOKED));
            bookingRepo.save(booking);

            wsTemplate.convertAndSend("/topic/seats/" + booking.getTrain().getId(),
                    "Booking PNR " + pnr + " confirmed!");
        } else {
            // Payment failed - release held seats
            booking.getSeats().forEach(seat -> seat.setStatus(Seat.SeatStatus.AVAILABLE));
            booking.setStatus(Booking.BookingStatus.CANCELLED);
            throw new RuntimeException("Payment failed - seats released");
        }
    }

    private PaymentMethod findPaymentMethod(Long paymentId, Long userId) {
        PaymentMethod payment = paymentRepo.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment method not found"));
        if (!payment.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized payment method");
        }
        return payment;
    }

    public Booking approve(Long bookingId) {
        Booking booking = bookingRepo.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found: " + bookingId));

        if (!booking.getStatus().equals(Booking.BookingStatus.PENDING)) {
            throw new RuntimeException("Only PENDING bookings can be approved. Current status: " + booking.getStatus());
        }

        // Move seats from HELD to BOOKED
        booking.getSeats().forEach(seat -> seat.setStatus(Seat.SeatStatus.BOOKED));
        booking.setStatus(Booking.BookingStatus.CONFIRMED);

        Booking approvedBooking = bookingRepo.save(booking);

        // Real-time notification to all users viewing this train
        wsTemplate.convertAndSend("/topic/seats/" + booking.getTrain().getId(),
                "Booking " + booking.getPnr() + " APPROVED - Seats BOOKED");

        return approvedBooking;
    }

    public Booking reject(Long bookingId, String reason) {
        Booking booking = bookingRepo.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found: " + bookingId));

        if (!booking.getStatus().equals(Booking.BookingStatus.PENDING)) {
            throw new RuntimeException("Only PENDING bookings can be rejected. Current status: " + booking.getStatus());
        }

        // Release held seats back to AVAILABLE
        booking.getSeats().forEach(seat -> seat.setStatus(Seat.SeatStatus.AVAILABLE));
        booking.setStatus(Booking.BookingStatus.CANCELLED);
        booking.setRejectedReason(reason);  // Optional field in Booking entity

        Booking rejectedBooking = bookingRepo.save(booking);

        // Real-time notification
        wsTemplate.convertAndSend("/topic/seats/" + booking.getTrain().getId(),
                "Booking " + booking.getPnr() + " REJECTED - Reason: " + reason + " - Seats AVAILABLE");

        return rejectedBooking;
    }

    public Booking cancelBooking(Long userId, String pnr) {
        Booking booking = bookingRepo.findByPnr(pnr)
                .orElseThrow(() -> new RuntimeException("Booking not found for PNR: " + pnr));

        // Only owner can cancel
        if (!booking.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized - You can only cancel your own bookings");
        }

        // Handle different cancellation scenarios
        switch (booking.getStatus()) {
            case PENDING:
                // Release HELD seats
                booking.getSeats().forEach(seat -> seat.setStatus(Seat.SeatStatus.AVAILABLE));
                booking.setStatus(Booking.BookingStatus.CANCELLED);
                break;

            case CONFIRMED:
                // BOOKED seats → Check cancellation window (e.g., 2 hours before departure)
                if (isWithinCancellationWindow(booking.getTrain().getDepartureTime())) {
                    throw new RuntimeException("Cannot cancel - Less than 2 hours before departure");
                }
                // Release BOOKED seats (simulate refund logic)
                booking.getSeats().forEach(seat -> seat.setStatus(Seat.SeatStatus.AVAILABLE));
                booking.setStatus(Booking.BookingStatus.CANCELLED);
                // TODO: Trigger refund process
                break;

            case CANCELLED:
                throw new RuntimeException("Booking already cancelled");

            default:
                throw new RuntimeException("Invalid booking status for cancellation");
        }

        Booking cancelledBooking = bookingRepo.save(booking);

        wsTemplate.convertAndSend("/topic/seats/" + booking.getTrain().getId(),
                "Booking " + pnr + " CANCELLED by user - Seats now AVAILABLE");

        return cancelledBooking;
    }

    private boolean isWithinCancellationWindow(LocalDateTime departureTime) {
        return departureTime.isBefore(LocalDateTime.now().plusHours(2));
    }
}

