package com.tavernaluna.backend;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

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
public class ReservationEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, updatable = false)
    @Builder.Default
    private String reservationToken = UUID.randomUUID().toString();

    @NotNull(message = "Zeit darf nicht leer sein")
    private LocalDateTime startTime;

    @NotNull(message = "Zeit darf nicht leer sein")
    private LocalDateTime endTime;

    @NotNull(message = "Datum darf nicht leer sein")
    private LocalDate date;

    @Column(nullable = false)
    private String guestName;

    @Column()
    @Email
    private String guestEmail;

    @Column(nullable = false)
    @Pattern(regexp = "^[+]?[0-9\\s\\-/()]+$")  // Optional: Format-Validation
    private String guestPhoneNumber;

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
