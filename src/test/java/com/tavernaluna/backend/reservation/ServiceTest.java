package com.tavernaluna.backend.reservation;

import com.tavernaluna.backend.Reservation;
import com.tavernaluna.backend.ReservationRepository;
import com.tavernaluna.backend.ReservationService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.ArgumentMatchers.any;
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
    void testGetReservationsByUserId() throws Exception {

        List<Reservation> reservationList = ReservationTestFactory.getReservations(randomUserId);
        when(reservationRepository.findByUserId(any())).thenReturn(Collections.emptyList());
        when(reservationRepository.findByUserId(randomUserId)).thenReturn(reservationList);

        assertThat(reservationService.getReservationsByUserId(randomUserId)).isEqualTo(reservationList);
        assertThat(reservationService.getReservationsByUserId("")).isEqualTo(Collections.emptyList());
    }

    @Test
    @DisplayName("Getting all reservations at a specific time and data")
    void testGetReservationByTimeAndData() throws Exception {
        LocalDate specificDate = LocalDate.EPOCH;
        LocalTime startTime = LocalTime.MIN;
        LocalTime endTime = LocalTime.MIN.plusHours(1);
        List<Reservation> reservationList = ReservationTestFactory.getReservations(randomUserId);

        when(reservationRepository.findBySpecificDate(specificDate, startTime, endTime)).thenReturn(reservationList);

        assertThat(reservationService.getReservationsBySpecificDate(specificDate, startTime, endTime)).isEqualTo(reservationList);
    }
}
