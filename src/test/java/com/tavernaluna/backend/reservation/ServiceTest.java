package com.tavernaluna.backend.reservation;

import com.tavernaluna.backend.DTO.ReservationCreateDto;
import com.tavernaluna.backend.ReservationEntity;
import com.tavernaluna.backend.ReservationRepository;
import com.tavernaluna.backend.ReservationService;
import com.tavernaluna.backend.ReservationStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static com.tavernaluna.backend.reservation.ReservationTestUtil.futureStart;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @InjectMocks
    private ReservationService reservationService;

    private final String randomUserId = "userid-123";

    @Test
    @DisplayName("getting all reservations by userId")
    void testGetReservationsByUserId() {
        List<ReservationEntity> reservationList = ReservationTestFactory.getReservations(randomUserId);
        when(reservationRepository.findByUserId(any())).thenReturn(Collections.emptyList());
        when(reservationRepository.findByUserId(randomUserId)).thenReturn(reservationList);

        assertThat(reservationService.getReservationsByUserId(randomUserId)).isEqualTo(reservationList);
        assertThat(reservationService.getReservationsByUserId("")).isEqualTo(Collections.emptyList());
    }

    @Test
    @DisplayName("Getting all reservations at a specific time and date")
    void testGetReservationByTimeAndData() {
        LocalDate specificDate = LocalDate.EPOCH;
        LocalDateTime startTime = specificDate.atStartOfDay();
        LocalDateTime endTime = startTime.plusHours(1);
        List<ReservationEntity> reservationList = ReservationTestFactory.getReservations(randomUserId);

        when(reservationRepository.findBySpecificDate(specificDate, startTime, endTime)).thenReturn(reservationList);

        assertThat(reservationService.getReservationsBySpecificDate(specificDate, startTime, endTime)).isEqualTo(reservationList);
    }

    @Test
    @DisplayName("Creating a reservation maps all dto fields, sets the userId and saves it as PENDING")
    void testCreateReservation() {
        LocalDateTime start = futureStart();
        LocalDateTime end = start.plusHours(2);
        ReservationCreateDto dto = ReservationTestFactory.createDto(start.toLocalDate(), start, end);
        when(reservationRepository.save(any(ReservationEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ReservationEntity result = reservationService.createReservation(dto, randomUserId);

        ArgumentCaptor<ReservationEntity> captor = ArgumentCaptor.forClass(ReservationEntity.class);
        verify(reservationRepository).save(captor.capture());
        ReservationEntity saved = captor.getValue();
        assertThat(result).isSameAs(saved);
        assertThat(saved.getDate()).isEqualTo(start.toLocalDate());
        assertThat(saved.getStartTime()).isEqualTo(start);
        assertThat(saved.getEndTime()).isEqualTo(end);
        assertThat(saved.getGuestName()).isEqualTo("Casper Zielinski");
        assertThat(saved.getGuestEmail()).isEqualTo("casper@example.com");
        assertThat(saved.getGuestPhoneNumber()).isEqualTo("+43 123");
        assertThat(saved.getPrice()).isEqualTo(25.5);
        assertThat(saved.getUserId()).isEqualTo(randomUserId);
        assertThat(saved.getStatus()).isEqualTo(ReservationStatus.PENDING);
        assertThat(saved.getReservationToken()).isNotBlank();
    }

    @Test
    @DisplayName("Creating a reservation with endTime before or equal to startTime throws")
    void testCreateReservationEndBeforeStart() {
        LocalDateTime start = futureStart();
        ReservationCreateDto endBefore = ReservationTestFactory.createDto(start.toLocalDate(), start, start.minusHours(1));
        ReservationCreateDto endEqual = ReservationTestFactory.createDto(start.toLocalDate(), start, start);

        assertThatThrownBy(() -> reservationService.createReservation(endBefore, randomUserId))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> reservationService.createReservation(endEqual, randomUserId))
                .isInstanceOf(IllegalArgumentException.class);
        verify(reservationRepository, never()).save(any());
    }

    @Test
    @DisplayName("Creating a reservation whose date does not match the startTime date throws")
    void testCreateReservationDateMismatch() {
        LocalDateTime start = futureStart();
        ReservationCreateDto dto = ReservationTestFactory.createDto(start.toLocalDate().plusDays(1), start, start.plusHours(2));

        assertThatThrownBy(() -> reservationService.createReservation(dto, randomUserId))
                .isInstanceOf(IllegalArgumentException.class);
        verify(reservationRepository, never()).save(any());
    }
}
