package com.tavernaluna.backend.reservation;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Shared helpers for reservation tests.
 */
public final class ReservationTestUtil {

    private ReservationTestUtil() {
    }

    /**
     * A start time safely in the future (in two days at 18:00), so the {@code @Future} validation passes.
     */
    public static LocalDateTime futureStart() {
        return LocalDate.now().plusDays(2).atTime(18, 0);
    }

    /**
     * End time for {@link #futureStart()} (two hours later).
     */
    public static LocalDateTime futureEnd() {
        return futureStart().plusHours(2);
    }
}
