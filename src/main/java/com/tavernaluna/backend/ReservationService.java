package com.tavernaluna.backend;

import com.tavernaluna.backend.DTO.ReservationCreateDto;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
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

    public Optional<ReservationEntity> getReservationsById(Long id, String userId) {
        return repository.findById(id).filter(reservation -> userId != null && userId.equals(reservation.getUserId()));
    }

    public List<ReservationEntity> getReservationsByUserId(String userId) {
        return repository.findByUserId(userId);
    }

    /**
     * Creates a new reservation from the given DTO and stores it with status PENDING.
     * <p>
     * TODO: tableNumbers are not persisted yet and there is no table conflict check.
     *
     * @param createDto validated reservation data from the client
     * @param userId    id of the user session that owns the reservation
     * @return the saved reservation
     * @throws IllegalArgumentException if the time range is invalid
     */
    public ReservationEntity createReservation(ReservationCreateDto createDto, String userId) {
        if (!createDto.getEndTime().isAfter(createDto.getStartTime())) {
            throw new IllegalArgumentException("Die Endzeit muss nach der Startzeit liegen");
        }
        if (!createDto.getStartTime().toLocalDate().equals(createDto.getDate())) {
            throw new IllegalArgumentException("Das Datum muss mit dem Datum der Startzeit übereinstimmen");
        }

        ReservationEntity reservation = ReservationEntity.builder()
                .date(createDto.getDate())
                .startTime(createDto.getStartTime())
                .endTime(createDto.getEndTime())
                .guestName(createDto.getGuestName())
                .guestEmail(createDto.getGuestEmail())
                .guestPhoneNumber(createDto.getGuestPhone())
                .price(createDto.getPrice())
                .userId(userId)
                .build();

        return repository.save(reservation);
    }

    public List<ReservationEntity> getReservationsBySpecificDate(LocalDate specificDate, LocalDateTime startTime, LocalDateTime endTime) {
        return repository.findBySpecificDate(specificDate, startTime, endTime);
    }
}
