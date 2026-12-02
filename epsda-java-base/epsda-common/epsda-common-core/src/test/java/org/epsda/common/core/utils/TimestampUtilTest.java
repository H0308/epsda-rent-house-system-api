package org.epsda.common.core.utils;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mockStatic;

/**
 * 时间戳工具类单元测试。
 *
 * @author EPSDA
 * @since 2026/11/20
 */
class TimestampUtilTest {

    @Test
    void testCurrentTimestamp() {
        Instant now = Instant.parse("2024-01-31T23:59:59.123Z");
        long expectedSeconds = now.getEpochSecond();
        long expectedMillis = now.toEpochMilli();

        try (MockedStatic<Instant> clock = mockStatic(Instant.class)) {
            clock.when(Instant::now).thenReturn(now);

            assertEquals(expectedSeconds, TimestampUtil.getCurrentSeconds());
            assertEquals(expectedMillis, TimestampUtil.getCurrentMillis());
        }
    }

    @Test
    void testFutureSecondsDaysAndMonths() {
        OffsetDateTime now = OffsetDateTime.parse("2024-01-31T23:59:59.123Z");
        Instant secondsLater = Instant.parse("2024-02-01T00:00:01.123Z");
        Instant daysLater = Instant.parse("2024-02-02T23:59:59.123Z");
        Instant monthsLater = Instant.parse("2024-02-29T23:59:59.123Z");

        try (MockedStatic<OffsetDateTime> clock = mockStatic(OffsetDateTime.class)) {
            clock.when(() -> OffsetDateTime.now(ZoneOffset.UTC)).thenReturn(now);

            assertEquals(secondsLater.getEpochSecond(), TimestampUtil.getSecondsLaterSeconds(2L));
            assertEquals(secondsLater.toEpochMilli(), TimestampUtil.getSecondsLaterMillis(2L));
            assertEquals(daysLater.getEpochSecond(), TimestampUtil.getDaysLaterSeconds(2L));
            assertEquals(daysLater.toEpochMilli(), TimestampUtil.getDaysLaterMillis(2L));
            assertEquals(monthsLater.getEpochSecond(), TimestampUtil.getMonthsLaterSeconds(1L));
            assertEquals(monthsLater.toEpochMilli(), TimestampUtil.getMonthsLaterMillis(1L));
        }
    }

    @Test
    void testFutureYearFromLeapDay() {
        OffsetDateTime now = OffsetDateTime.parse("2024-02-29T12:30:00.456Z");
        Instant yearLater = Instant.parse("2025-02-28T12:30:00.456Z");

        try (MockedStatic<OffsetDateTime> clock = mockStatic(OffsetDateTime.class)) {
            clock.when(() -> OffsetDateTime.now(ZoneOffset.UTC)).thenReturn(now);

            assertEquals(yearLater.getEpochSecond(), TimestampUtil.getYearsLaterSeconds(1L));
            assertEquals(yearLater.toEpochMilli(), TimestampUtil.getYearsLaterMillis(1L));
        }
    }

    @Test
    void testZeroOffsets() {
        OffsetDateTime now = OffsetDateTime.parse("2024-01-31T23:59:59.123Z");
        long expectedSeconds = now.toEpochSecond();
        long expectedMillis = now.toInstant().toEpochMilli();

        try (MockedStatic<OffsetDateTime> clock = mockStatic(OffsetDateTime.class)) {
            clock.when(() -> OffsetDateTime.now(ZoneOffset.UTC)).thenReturn(now);

            assertEquals(expectedSeconds, TimestampUtil.getSecondsLaterSeconds(0L));
            assertEquals(expectedMillis, TimestampUtil.getSecondsLaterMillis(0L));
            assertEquals(expectedSeconds, TimestampUtil.getDaysLaterSeconds(0L));
            assertEquals(expectedMillis, TimestampUtil.getDaysLaterMillis(0L));
            assertEquals(expectedSeconds, TimestampUtil.getMonthsLaterSeconds(0L));
            assertEquals(expectedMillis, TimestampUtil.getMonthsLaterMillis(0L));
            assertEquals(expectedSeconds, TimestampUtil.getYearsLaterSeconds(0L));
            assertEquals(expectedMillis, TimestampUtil.getYearsLaterMillis(0L));
        }
    }

    @Test
    void testNegativeOffsets() {
        assertThrows(IllegalArgumentException.class, () -> TimestampUtil.getSecondsLaterSeconds(-1L));
        assertThrows(IllegalArgumentException.class, () -> TimestampUtil.getSecondsLaterMillis(-1L));
        assertThrows(IllegalArgumentException.class, () -> TimestampUtil.getDaysLaterSeconds(-1L));
        assertThrows(IllegalArgumentException.class, () -> TimestampUtil.getDaysLaterMillis(-1L));
        assertThrows(IllegalArgumentException.class, () -> TimestampUtil.getMonthsLaterSeconds(-1L));
        assertThrows(IllegalArgumentException.class, () -> TimestampUtil.getMonthsLaterMillis(-1L));
        assertThrows(IllegalArgumentException.class, () -> TimestampUtil.getYearsLaterSeconds(-1L));
        assertThrows(IllegalArgumentException.class, () -> TimestampUtil.getYearsLaterMillis(-1L));
    }

    @Test
    void testTimestampDifferences() {
        assertEquals(3L, TimestampUtil.differenceInSeconds(-1L, 2L));
        assertEquals(-3L, TimestampUtil.differenceInSeconds(2L, -1L));
        assertEquals(0L, TimestampUtil.differenceInSeconds(2L, 2L));

        assertEquals(250L, TimestampUtil.differenceInMillis(1_000L, 1_250L));
        assertEquals(-250L, TimestampUtil.differenceInMillis(1_250L, 1_000L));
        assertEquals(0L, TimestampUtil.differenceInMillis(1_000L, 1_000L));
    }

    @Test
    void testTimestampDifferenceOverflow() {
        assertThrows(ArithmeticException.class, () -> TimestampUtil.differenceInSeconds(-1L, Long.MAX_VALUE));
        assertThrows(ArithmeticException.class, () -> TimestampUtil.differenceInSeconds(1L, Long.MIN_VALUE));
        assertThrows(ArithmeticException.class, () -> TimestampUtil.differenceInMillis(-1L, Long.MAX_VALUE));
        assertThrows(ArithmeticException.class, () -> TimestampUtil.differenceInMillis(1L, Long.MIN_VALUE));
    }
}
