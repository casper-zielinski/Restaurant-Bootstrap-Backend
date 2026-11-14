package com.tavernaluna.backend;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;

/**
 * Entity class representing a restaurant reservation.
 * Stores reservation details including time, date, price, and table assignments.
 */
@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Reservation {
    @Id
    @NotBlank(message = "ID darf nicht leer sein")
    private String id;

    @NotNull(message = "Zeit darf nicht leer sein")
    private LocalTime startTime;

    @NotNull(message = "Zeit darf nicht leer sein")
    private LocalTime endTime;

    @NotNull(message = "Datum darf nicht leer sein")
    private LocalDate date;

    @Column(nullable = false)
    private String name;

    @Column()
    @Email
    private String email;

    @Column(nullable = false)
    @Pattern(regexp = "^[+]?[0-9\\s\\-/()]+$")  // Optional: Format-Validation
    private String phoneNumber;

    @NotNull(message = "Preis darf nicht null sein")
    @Min(value = 0, message = "Preis muss positiv sein")
    private Double price;

    @Column
    private String userId;

    @NotNull(message = "Status darf nicht null sein")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ReservationStatus status = ReservationStatus.PENDING;
}
