package com.cinema.common.core.constant;
public final class CinemaRedisKey {
    private CinemaRedisKey() {}
    public static final String MOVIE_HOT_TOP = "MOVIE_HOT_TOP";
    public static final String MOVIE_DETAIL = "MOVIE_DETAIL:{movieId}";
    public static final String MOVIE_LIST_CACHE = "MOVIE_LIST_CACHE:{page}:{size}";
    public static final String SCREENING_SEAT = "SCREENING_SEAT:{screeningId}";
    public static final String SCREENING_LOCK = "SCREENING_LOCK:{cinemaId}:{hallId}:{date}";
    public static final String SEAT_TEMP_LOCK = "SEAT_TEMP_LOCK:{screeningId}:{seatCode}";
    public static final String ORDER_IDEMPOTENT = "ORDER_IDEMPOTENT:{userId}:{screeningId}:{date}";
    public static final String PAYMENT_IDEMPOTENT = "PAYMENT_IDEMPOTENT:{orderId}";
    public static final String CAPTCHA = "CAPTCHA:{uuid}";
    public static final String SMS_CODE = "SMS_CODE:{phone}";
    public static final String LOGIN_FAIL = "LOGIN_FAIL:{username}";
    public static final String LOGIN_LOCKED = "LOGIN_LOCKED:{username}";
    public static final String USER_TOKEN = "USER_TOKEN:{token}";
    public static final String USER_INFO = "USER_INFO:{userId}";
    public static final String HALL_SEAT_MAP = "HALL_SEAT_MAP:{hallId}";
    public static final String API_RATE_LIMIT = "API_RATE_LIMIT:{ip}:{api}";
    public static final String SEARCH_HOT_WORDS = "SEARCH_HOT_WORDS";
    public static final String DLQ_RETRY_COUNT = "DLQ_RETRY:{msgId}";
}
