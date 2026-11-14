package com.tavernaluna.backend.DTO;

import jakarta.validation.constraints.*;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
public class ReservationCreateDto {
    @NotBlank(message = "Name darf nicht leer sein")
    String guestName;

    @Email(message = "Bitte eine gültige E-Mail-Adresse eingeben")
    String guestEmail;

    @NotBlank(message = "Telefonnummer darf nicht leer sein")
    String guestPhone;

    @NotNull(message = "Datum darf nicht leer sein")
    private LocalDate date;

    @NotNull(message = "Startzeit fehlt")
    @Future(message = "Die Reservierung muss in der Zukunft liegen")
    LocalDateTime startTime;

    @NotNull(message = "Endzeit fehlt")
    @Future(message = "Die Endzeit muss in der Zukunft liegen")
    LocalDateTime endTime;

    @NotNull(message = "Preis darf nicht leer sein")
    @Min(value = 0, message = "Preis muss positiv sein")
    Double price;

    @NotEmpty(message = "Es muss mindestens ein Tisch ausgewählt werden")
    List<Integer> tableNumbers;
}
