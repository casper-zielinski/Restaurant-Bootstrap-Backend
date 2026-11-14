package com.tavernaluna.backend;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface ReservationRepository extends
        JpaRepository<Reservation, String> {
    List<Reservation> findByUserId(String userId);

    @Query("""
                SELECT r FROM Reservation r
                WHERE r.date = :date
                AND r.startTime < :endTime
                AND r.endTime > :startTime
                AND r.status <> com.tavernaluna.backend.ReservationStatus.CANCELLED
            """)
    List<Reservation> findBySpecificDate(
            @Param("date") LocalDate date,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime
    );
}
