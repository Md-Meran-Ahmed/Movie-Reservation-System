package com.meran.moviereservation.controller;

import com.meran.moviereservation.model.Reservation;
import com.meran.moviereservation.model.ShowTime;
import com.meran.moviereservation.repository.ReservationRepository;
import com.meran.moviereservation.repository.ShowTimeRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationRepository reservationRepository;
    private final ShowTimeRepository showTimeRepository;

    public ReservationController(
            ReservationRepository reservationRepository,
            ShowTimeRepository showTimeRepository) {

        this.reservationRepository = reservationRepository;
        this.showTimeRepository = showTimeRepository;
    }

    // View all reservations
    @GetMapping
    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }

    // View a reservation by ID
    @GetMapping("/{id}")
    public ResponseEntity<Reservation> getReservationById(
            @PathVariable Long id) {

        return reservationRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Book seats
    @PostMapping
    @Transactional
    public ResponseEntity<?> bookSeats(
            @RequestBody Reservation reservation) {

        if (reservation.getShowTime() == null
                || reservation.getShowTime().getId() == null) {
            return ResponseEntity.badRequest()
                    .body("A valid showtime ID is required.");
        }

        if (reservation.getCustomerName() == null
                || reservation.getCustomerName().isBlank()) {
            return ResponseEntity.badRequest()
                    .body("Customer name is required.");
        }

        if (reservation.getSeatsBooked() <= 0) {
            return ResponseEntity.badRequest()
                    .body("Seats booked must be greater than zero.");
        }

        Long showTimeId = reservation.getShowTime().getId();

        ShowTime showTime = showTimeRepository.findById(showTimeId)
                .orElse(null);

        if (showTime == null) {
            return ResponseEntity.notFound().build();
        }

        if (showTime.getAvailableSeats()
                < reservation.getSeatsBooked()) {
            return ResponseEntity.badRequest()
                    .body("Not enough seats available.");
        }

        // Reduce the available seat count
        showTime.setAvailableSeats(
                showTime.getAvailableSeats()
                        - reservation.getSeatsBooked());

        showTimeRepository.save(showTime);

        // Save the reservation
        reservation.setShowTime(showTime);
        reservation.setBookingTime(LocalDateTime.now());

        Reservation savedReservation =
                reservationRepository.save(reservation);

        return ResponseEntity.ok(savedReservation);
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<?> cancelReservation(@PathVariable Long id) {

        Reservation reservation = reservationRepository.findById(id).orElse(null);

        if (reservation == null) {
            return ResponseEntity.notFound().build();
        }

        ShowTime showTime = reservation.getShowTime();

        showTime.setAvailableSeats(
                showTime.getAvailableSeats() + reservation.getSeatsBooked()
        );

        showTimeRepository.save(showTime);
        reservationRepository.delete(reservation);

        return ResponseEntity.ok("Reservation cancelled successfully!");
    }
}