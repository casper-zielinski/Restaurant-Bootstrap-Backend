package com.tavernaluna.backend.reservation;

import com.tavernaluna.backend.Constants.CookieConstants;
import com.tavernaluna.backend.DTO.ReservationCreateDto;
import com.tavernaluna.backend.ReservationController;
import com.tavernaluna.backend.ReservationEntity;
import com.tavernaluna.backend.ReservationService;
import jakarta.servlet.http.Cookie;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static com.tavernaluna.backend.reservation.ReservationTestUtil.futureEnd;
import static com.tavernaluna.backend.reservation.ReservationTestUtil.futureStart;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ReservationController.class)
@AutoConfigureMockMvc(addFilters = false)
public class ControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ReservationService reservationService;

    private final Long randomId = 121323L;
    private final String randomUserId = "user-123";

    @Test
    @DisplayName("Getting all Reservations a specific user has without userId, with wrong userId and correct userId")
    void testGetUserReservations() throws Exception {
        List<ReservationEntity> mockData = ReservationTestFactory.getReservations(randomUserId);

        when(reservationService.getReservationsByUserId(randomUserId)).thenReturn(mockData);

        mockMvc.perform(get("/reservations"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("No user session found"));

        mockMvc.perform(get("/reservations").cookie(new Cookie(CookieConstants.userId, "randomUserId")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(0))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Successfully fetched User Reservations"));

        mockMvc.perform(get("/reservations").cookie(new Cookie(CookieConstants.userId, randomUserId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Successfully fetched User Reservations"))
                .andExpect(jsonPath("$.data.length()").value(4))
                .andExpect(jsonPath("$.data[0].id").value(mockData.getFirst().getId()))
                .andExpect(jsonPath("$.data[1].guestName").value(mockData.get(1).getGuestName()))
                .andExpect(jsonPath("$.data[2].startTime").value(Matchers.startsWith("1970-01-01T00:00")))
                .andExpect(jsonPath("$.data[3].guestPhoneNumber").value("+43 343435 3553434 434"))
                .andExpect(jsonPath("$.data[3].price").value(12.22))
                .andExpect(jsonPath("$.data[0].date").value(LocalDate.EPOCH.toString()));
    }

    @Test
    @DisplayName("Getting Reservation by Id without Cookie, with wrong Cookie, and with correct Cookie")
    void testGetReservationById() throws Exception {
        ReservationEntity reservation = ReservationTestFactory.create(randomId, randomUserId);

        when(reservationService.getReservationsById(randomId, randomUserId)).thenReturn(Optional.of(reservation));

        mockMvc.perform(get("/reservations/" + randomId))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/reservations/" + randomId).cookie(new Cookie(CookieConstants.userId, "anotherRandomUserId")))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/reservations/" + 999L).cookie(new Cookie(CookieConstants.userId, randomUserId)))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/reservations/" + randomId).cookie(new Cookie(CookieConstants.userId, randomUserId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value(String.format("Successfully fetched reservation with id:%s", randomId)))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(randomId))
                .andExpect(jsonPath("$.data.guestName").value(reservation.getGuestName()))
                .andExpect(jsonPath("$.data.price").value(reservation.getPrice()))
                .andExpect(jsonPath("$.data.guestPhoneNumber").value(reservation.getGuestPhoneNumber()))
                .andExpect(jsonPath("$.data.date").value(reservation.getDate().toString()))
                .andExpect(jsonPath("$.data.startTime").value(Matchers.startsWith("1970-01-01T00:00")))
                .andExpect(jsonPath("$.data.userId").value(randomUserId));
    }

    // userId cannot be fully tested since service is mocked
    @Test
    @DisplayName("Creating Reservation without userId sets a userId cookie")
    void testCreateReservationWithoutUserId() throws Exception {
        ReservationEntity reservation = ReservationTestFactory.create(randomId, "generated");

        when(reservationService.createReservation(any(ReservationCreateDto.class), anyString())).thenReturn(reservation);

        mockMvc.perform(post("/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ReservationTestFactory.createDtoJson(futureStart().toLocalDate(), futureStart(), futureEnd())))
                .andExpect(status().isCreated())
                .andExpect(cookie().exists(CookieConstants.userId))
                .andExpect(jsonPath("$.message").value("Successfully created new reservation"))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(randomId))
                .andExpect(jsonPath("$.data.guestName").value(reservation.getGuestName()))
                .andExpect(jsonPath("$.data.status").value("CONFIRMED"));
    }

    @Test
    @DisplayName("Creating Reservation with an existing userId passes the cookie userId to the service")
    void testCreateReservationWithUserId() throws Exception {
        ReservationEntity reservation = ReservationTestFactory.create(randomId, randomUserId);

        when(reservationService.createReservation(any(ReservationCreateDto.class), eq(randomUserId))).thenReturn(reservation);

        mockMvc.perform(post("/reservations")
                        .cookie(new Cookie(CookieConstants.userId, randomUserId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ReservationTestFactory.createDtoJson(futureStart().toLocalDate(), futureStart(), futureEnd())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(randomId))
                .andExpect(jsonPath("$.data.userId").value(randomUserId));
    }

    @Test
    @DisplayName("Creating Reservation with invalid body returns 400")
    void testCreateReservationInvalidBody() throws Exception {
        mockMvc.perform(post("/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"guestName\":\"\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Creating Reservation with invalid time range returns 400 with message")
    void testCreateReservationInvalidTimeRange() throws Exception {
        when(reservationService.createReservation(any(ReservationCreateDto.class), anyString()))
                .thenThrow(new IllegalArgumentException("Die Endzeit muss nach der Startzeit liegen"));

        mockMvc.perform(post("/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ReservationTestFactory.createDtoJson(futureStart().toLocalDate(), futureStart(), futureEnd())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errorMessage").value("Die Endzeit muss nach der Startzeit liegen"));
    }
}
