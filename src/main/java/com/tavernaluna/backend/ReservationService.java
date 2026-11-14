package com.tavernaluna.backend;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

/**
 * Business Logik
 */
@Service
public class ReservationService {

    private final ReservationRepository repository;

    public ReservationService(ReservationRepository repository) {
        this.repository = repository;
    }

    public Optional<Reservation> getReservationsById(String id, String userId) {
        return repository.findById(id).filter(reservation -> reservation.getUserId().equals(userId));
    }

    public List<Reservation> getReservationsByUserId(String userId) {
        return repository.findByUserId(userId);
    }

    public Reservation createReservation(Reservation reservation) {
        return repository.save(reservation);
    }

    public List<Reservation> getReservationsBySpecificDate(LocalDate specificDate, LocalTime startTime, LocalTime endTime) {
        return repository.findBySpecificDate(specificDate, startTime, endTime);
    }
}
