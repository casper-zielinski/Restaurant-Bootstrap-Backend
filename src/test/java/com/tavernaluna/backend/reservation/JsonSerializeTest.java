package com.tavernaluna.backend.reservation;

import com.tavernaluna.backend.Reservation;
import com.tavernaluna.backend.ReservationStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;

import java.io.IOException;
import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;


@JsonTest
class JsonSerializeTest {
    private final String testFile = "expected.json";
    private final String testFileNoUserID = "noUserId.json";

    @Autowired
    private JacksonTester<Reservation> json;

    @Test
    void reservationSerializationTest() throws IOException {
        Reservation reservation = ReservationTestFactory.create("r5", "123-345");
        assertThat(json.write(reservation)).isStrictlyEqualToJson(testFile);
        assertThat(json.write(reservation)).hasJsonPathStringValue("$.startTime", "00:00:00");
        assertThat(json.write(reservation)).hasJsonPathStringValue("$.endTime", "02:00:00");
        assertThat(json.write(reservation)).hasJsonPathStringValue("$.status", "CONFIRMED");
        assertThat(json.write(reservation)).doesNotHaveJsonPath("$.tables");
        assertThat(json.write(reservation)).doesNotHaveJsonPath("$.time");
        assertThat(json.write(reservation)).hasJsonPathValue("$.id", reservation.getId());
        assertThat(json.write(reservation)).hasJsonPathValue("$.userId", reservation.getUserId());
        assertThat(json.write(reservation)).extractingJsonPathValue("$.email").isNull();
        assertThat(json.write(reservation)).hasJsonPathNumberValue("$.price", reservation.getPrice());
        assertThat(json.write(reservation)).doesNotHaveJsonPath("$.IBAN");
    }

    @Test
    void reservationSerializationTestWithNoUserID() throws IOException {
        Reservation reservation = ReservationTestFactory.create("r5", null);
        assertThat(json.write(reservation)).isStrictlyEqualToJson(testFileNoUserID);
        assertThat(json.write(reservation)).hasJsonPathStringValue("$.startTime", "00:00:00");
        assertThat(json.write(reservation)).hasJsonPathStringValue("$.endTime", "02:00:00");
        assertThat(json.write(reservation)).hasJsonPathStringValue("$.status", "CONFIRMED");
        assertThat(json.write(reservation)).doesNotHaveJsonPath("$.tables");
        assertThat(json.write(reservation)).doesNotHaveJsonPath("$.time");
        assertThat(json.write(reservation)).hasJsonPathValue("$.id", reservation.getId());
        assertThat(json.write(reservation)).extractingJsonPathValue("$.userId").isNull();
        assertThat(json.write(reservation)).extractingJsonPathValue("$.email").isNull();
        assertThat(json.write(reservation)).hasJsonPathNumberValue("$.price", reservation.getPrice());
        assertThat(json.write(reservation)).doesNotHaveJsonPath("$.IBAN");
    }

    @Test
    void reservationDeserializationTest() throws Exception {
        Reservation reservation = json.readObject(testFile);
        assertThat(reservation.getEmail()).isNull();
        assertThat(reservation.getId()).isEqualTo("r5");
        assertThat(reservation.getStartTime()).isEqualTo(LocalTime.MIN);
        assertThat(reservation.getEndTime()).isEqualTo(LocalTime.MIN.plusHours(2));
        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.CONFIRMED);
    }

    @Test
    void reservationDeserializationTestWithNoUserId() throws Exception {
        Reservation reservation = json.readObject(testFileNoUserID);
        assertThat(reservation.getEmail()).isNull();
        assertThat(reservation.getId()).isEqualTo("r5");
        assertThat(reservation.getStartTime()).isEqualTo(LocalTime.MIN);
        assertThat(reservation.getEndTime()).isEqualTo(LocalTime.MIN.plusHours(2));
        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.CONFIRMED);
        assertThat(reservation.getUserId()).isNull();
    }

    @Test
    void reservationDeserializationWithoutStatusDefaultsToPending() throws Exception {
        String content = """
                {"id":"r9","startTime":"18:00:00","endTime":"20:00:00","date":"1970-01-01",
                 "price":1.0,"name":"A","phoneNumber":"123"}
                """;
        Reservation reservation = json.parseObject(content);
        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.PENDING);
    }
}
