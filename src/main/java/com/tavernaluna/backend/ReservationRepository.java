package com.tavernaluna.backend;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository extends
        JpaRepository<ReservationEntity, Long> {
    List<ReservationEntity> findByUserId(String userId);

    @Query("""
                SELECT r FROM ReservationEntity r
                WHERE r.date = :date
                AND r.startTime < :endTime
                AND r.endTime > :startTime
                AND r.status <> com.tavernaluna.backend.ReservationStatus.CANCELLED
            """)
    List<ReservationEntity> findBySpecificDate(
            @Param("date") LocalDate date,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );
}
