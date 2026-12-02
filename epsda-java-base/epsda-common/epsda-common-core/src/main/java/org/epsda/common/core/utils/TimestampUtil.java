package org.epsda.common.core.utils;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;

/**
 * Unix 时间戳工具类。
 * 未来时间以调用时刻为基准，天、月、年按 UTC 日历计算。
 * 目标月份没有对应日期时，取目标月份的最后一天。
 * 未来时间的偏移量为零时返回当前时间戳，为负数时抛出 {@link IllegalArgumentException}。
 *
 * @author EPSDA
 * @since 2026/11/20
 */
public final class TimestampUtil {

    private TimestampUtil() {
    }

    /**
     * @return 当前秒级时间戳
     */
    public static long getCurrentSeconds() {
        return Instant.now().getEpochSecond();
    }

    /**
     * @return 当前毫秒级时间戳
     */
    public static long getCurrentMillis() {
        return Instant.now().toEpochMilli();
    }

    /**
     * @param seconds 向后推算的秒数
     * @return 目标秒级时间戳
     */
    public static long getSecondsLaterSeconds(long seconds) {
        return getFutureInstant(seconds, ChronoUnit.SECONDS).getEpochSecond();
    }

    /**
     * @param seconds 向后推算的秒数
     * @return 目标毫秒级时间戳
     */
    public static long getSecondsLaterMillis(long seconds) {
        return getFutureInstant(seconds, ChronoUnit.SECONDS).toEpochMilli();
    }

    /**
     * @param days 向后推算的天数
     * @return 目标秒级时间戳
     */
    public static long getDaysLaterSeconds(long days) {
        return getFutureInstant(days, ChronoUnit.DAYS).getEpochSecond();
    }

    /**
     * @param days 向后推算的天数
     * @return 目标毫秒级时间戳
     */
    public static long getDaysLaterMillis(long days) {
        return getFutureInstant(days, ChronoUnit.DAYS).toEpochMilli();
    }

    /**
     * @param months 向后推算的自然月数
     * @return 目标秒级时间戳
     */
    public static long getMonthsLaterSeconds(long months) {
        return getFutureInstant(months, ChronoUnit.MONTHS).getEpochSecond();
    }

    /**
     * @param months 向后推算的自然月数
     * @return 目标毫秒级时间戳
     */
    public static long getMonthsLaterMillis(long months) {
        return getFutureInstant(months, ChronoUnit.MONTHS).toEpochMilli();
    }

    /**
     * @param years 向后推算的自然年数
     * @return 目标秒级时间戳
     */
    public static long getYearsLaterSeconds(long years) {
        return getFutureInstant(years, ChronoUnit.YEARS).getEpochSecond();
    }

    /**
     * @param years 向后推算的自然年数
     * @return 目标毫秒级时间戳
     */
    public static long getYearsLaterMillis(long years) {
        return getFutureInstant(years, ChronoUnit.YEARS).toEpochMilli();
    }

    /**
     * @param startSeconds 起始秒级时间戳
     * @param endSeconds   结束秒级时间戳
     * @return 结束时间戳减去起始时间戳所得的秒数，可为负数
     * @throws ArithmeticException 差值超出 {@code long} 范围时抛出
     */
    public static long differenceInSeconds(long startSeconds, long endSeconds) {
        return Math.subtractExact(endSeconds, startSeconds);
    }

    /**
     * @param startMillis 起始毫秒级时间戳
     * @param endMillis   结束毫秒级时间戳
     * @return 结束时间戳减去起始时间戳所得的毫秒数，可为负数
     * @throws ArithmeticException 差值超出 {@code long} 范围时抛出
     */
    public static long differenceInMillis(long startMillis, long endMillis) {
        return Math.subtractExact(endMillis, startMillis);
    }

    private static Instant getFutureInstant(long amount, ChronoUnit unit) {
        if (amount < 0) {
            throw new IllegalArgumentException("Time offset must not be negative");
        }
        return OffsetDateTime.now(ZoneOffset.UTC).plus(amount, unit).toInstant();
    }
}
