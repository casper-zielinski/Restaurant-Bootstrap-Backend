package com.tavernaluna.backend.reservation;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tavernaluna.backend.DTO.ReservationCreateDto;
import com.tavernaluna.backend.ReservationEntity;
import com.tavernaluna.backend.ReservationStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public class ReservationTestFactory {

    private static final ObjectMapper MAPPER = new ObjectMapper().findAndRegisterModules();

    public static List<ReservationEntity> getReservations(String userId) {
        return List.of(
                create(5L, userId),
                create(6L, userId),
                create(7L, userId),
                create(8L, userId)
        );
    }

    public static ReservationEntity create(Long id, String userId) {
        return ReservationEntity.builder()
                .id(id)
                .reservationToken("token-" + id)
                .startTime(LocalDateTime.of(LocalDate.EPOCH, LocalTime.MIN))
                .endTime(LocalDateTime.of(LocalDate.EPOCH, LocalTime.MIN.plusHours(2)))
                .date(LocalDate.EPOCH)
                .guestName("Casper Zielinski")
                .guestEmail(null)
                .guestPhoneNumber("+43 343435 3553434 434")
                .price(12.22)
                .userId(userId)
                .status(ReservationStatus.CONFIRMED)
                .build();
    }

    /**
     * JSON body for POST /reservations, matching {@link ReservationCreateDto}.
     */
    public static String createDtoJson(LocalDate date, LocalDateTime start, LocalDateTime end) {
        return """
                {"guestName":"Casper Zielinski","guestEmail":"casper@example.com","guestPhone":"+43 123",
                 "date":"%s","startTime":"%s","endTime":"%s","price":25.5,"tableNumbers":[1,2]}
                """.formatted(date, start, end);
    }

    /**
     * Builds a create-DTO (which only has getters) by deserializing JSON.
     */
    public static ReservationCreateDto createDto(LocalDate date, LocalDateTime start, LocalDateTime end) {
        try {
            return MAPPER.readValue(createDtoJson(date, start, end), ReservationCreateDto.class);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
