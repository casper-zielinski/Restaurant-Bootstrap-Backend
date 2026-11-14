package com.tavernaluna.backend.reservation;

import com.tavernaluna.backend.Reservation;
import com.tavernaluna.backend.ReservationStatus;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class ReservationTestFactory {

    public static List<Reservation> getReservations(String userId) {
        return List.of(
                create("r5", userId),
                create("r6", userId),
                create("r7", userId),
                create("r8", userId)
        );
    }

    public static Reservation create(String id, String userId) {
        return Reservation.builder()
                .id(id)
                .startTime(LocalTime.MIN)
                .endTime(LocalTime.MIN.plusHours(2))
                .date(LocalDate.EPOCH)
                .name("Casper Zielinski")
                .email(null)
                .phoneNumber("+43 343435 3553434 434")
                .price(12.22)
                .userId(userId)
                .status(ReservationStatus.CONFIRMED)
                .build();
    }
}