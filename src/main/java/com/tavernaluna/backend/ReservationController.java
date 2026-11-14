package com.tavernaluna.backend;

import com.tavernaluna.backend.Constants.CookieConstants;
import com.tavernaluna.backend.DTO.ApiResponse;
import com.tavernaluna.backend.DTO.ReservationCreateDto;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * REST controller for managing restaurant reservations.
 * Provides API endpoints for retrieving and creating reservations.
 */
@RestController
@RequestMapping("/reservations")
public class ReservationController {

    private final ReservationService service;

    public ReservationController(ReservationService service) {
        this.service = service;
    }

    /**
     * Retrieves all reservations from the database.
     *
     * @return List of all reservations
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<ReservationEntity>>> getAllUserReservations(@CookieValue(value = "userId", required = false) String userId) {
        try {
            if (userId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.<List<ReservationEntity>>error("No user session found", null));
            }
            List<ReservationEntity> userReservationEntities = service.getReservationsByUserId(userId);
            return ResponseEntity.ok(ApiResponse.ok("Successfully fetched User Reservations", userReservationEntities));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResponse.<List<ReservationEntity>>error("Error fetching User Reservations", null, e.getMessage()));
        }
    }

    /**
     * Retrieves a specific reservation by its ID.
     *
     * @param id The reservation ID to search for
     * @return The reservation if found, otherwise 404 Not Found
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ReservationEntity>> getOneReservation(@CookieValue(value = "userId", required = false) String userId, @PathVariable Long id) {
        try {
            if (userId == null || userId.isBlank()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.<ReservationEntity>error("No user session found", null));
            }
            Optional<ReservationEntity> reservation = service.getReservationsById(id, userId);
            if (reservation.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.<ReservationEntity>error(String.format("Reservation with id:%s does not exist", id), null));
            } else {
                return ResponseEntity.ok(ApiResponse.ok(String.format("Successfully fetched reservation with id:%s", id), reservation.get()));
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResponse.<ReservationEntity>error(String.format("Error fetching Reservation with id:%s", id), null, e.getMessage()));
        }
    }

    /**
     * Creates a new reservation in the database.
     *
     * @param createDto The reservation data to save
     * @return The saved reservation, or error message on failure
     */
    @PostMapping
    public ResponseEntity<ApiResponse<ReservationEntity>> addReservation(@Valid @RequestBody ReservationCreateDto createDto, HttpServletResponse response, @CookieValue(value = "userId", required = false) String userId) {
        try {
            String ownerId = userId;
            if (ownerId == null) {
                ownerId = UUID.randomUUID().toString();
                response.addCookie(new Cookie(CookieConstants.userId, ownerId));
            }
            ReservationEntity createdReservationEntity = service.createReservation(createDto, ownerId);
            return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Successfully created new reservation", createdReservationEntity));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.<ReservationEntity>error("Invalid reservation", null, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResponse.<ReservationEntity>error("Error creating new reservation", null, e.getMessage()));
        }
    }
}
