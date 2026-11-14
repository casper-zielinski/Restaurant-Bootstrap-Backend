package com.tavernaluna.backend.reservation;

import com.tavernaluna.backend.ReservationEntity;
import com.tavernaluna.backend.ReservationStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;


@JsonTest
class JsonSerializeTest {
    private final String testFile = "expected.json";
    private final String testFileNoUserID = "noUserId.json";

    @Autowired
    private JacksonTester<ReservationEntity> json;

    @Test
    void reservationSerializationTest() throws IOException {
        ReservationEntity reservation = ReservationTestFactory.create(5L, "123-345");
        assertThat(json.write(reservation)).isStrictlyEqualToJson(testFile);
        assertThat(json.write(reservation)).hasJsonPathNumberValue("$.id", 5);
        assertThat(json.write(reservation)).hasJsonPathStringValue("$.reservationToken", "token-5");
        assertThat(json.write(reservation)).hasJsonPathStringValue("$.startTime", "1970-01-01T00:00:00");
        assertThat(json.write(reservation)).hasJsonPathStringValue("$.endTime", "1970-01-01T02:00:00");
        assertThat(json.write(reservation)).hasJsonPathStringValue("$.status", "CONFIRMED");
        assertThat(json.write(reservation)).hasJsonPathValue("$.userId", reservation.getUserId());
        assertThat(json.write(reservation)).extractingJsonPathValue("$.guestEmail").isNull();
        assertThat(json.write(reservation)).hasJsonPathNumberValue("$.price", reservation.getPrice());
        assertThat(json.write(reservation)).doesNotHaveJsonPath("$.tables");
        assertThat(json.write(reservation)).doesNotHaveJsonPath("$.IBAN");
    }

    @Test
    void reservationSerializationTestWithNoUserID() throws IOException {
        ReservationEntity reservation = ReservationTestFactory.create(5L, null);
        assertThat(json.write(reservation)).isStrictlyEqualToJson(testFileNoUserID);
        assertThat(json.write(reservation)).extractingJsonPathValue("$.userId").isNull();
        assertThat(json.write(reservation)).extractingJsonPathValue("$.guestEmail").isNull();
        assertThat(json.write(reservation)).hasJsonPathNumberValue("$.price", reservation.getPrice());
        assertThat(json.write(reservation)).doesNotHaveJsonPath("$.IBAN");
    }

    @Test
    void reservationDeserializationTest() throws Exception {
        ReservationEntity reservation = json.readObject(testFile);
        assertThat(reservation.getGuestEmail()).isNull();
        assertThat(reservation.getId()).isEqualTo(5L);
        assertThat(reservation.getStartTime()).isEqualTo(LocalDateTime.of(LocalDate.EPOCH, LocalTime.MIN));
        assertThat(reservation.getEndTime()).isEqualTo(LocalDateTime.of(LocalDate.EPOCH, LocalTime.of(2, 0)));
        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.CONFIRMED);
        assertThat(reservation.getUserId()).isEqualTo("123-345");
    }

    @Test
    void reservationDeserializationTestWithNoUserId() throws Exception {
        ReservationEntity reservation = json.readObject(testFileNoUserID);
        assertThat(reservation.getGuestEmail()).isNull();
        assertThat(reservation.getId()).isEqualTo(5L);
        assertThat(reservation.getUserId()).isNull();
    }

    @Test
    void reservationDeserializationWithoutStatusDefaultsToPending() throws Exception {
        String content = """
                {"id":9,"startTime":"1970-01-01T18:00:00","endTime":"1970-01-01T20:00:00","date":"1970-01-01",
                 "price":1.0,"guestName":"A","guestPhoneNumber":"123"}
                """;
        ReservationEntity reservation = json.parseObject(content);
        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.PENDING);
    }
}
