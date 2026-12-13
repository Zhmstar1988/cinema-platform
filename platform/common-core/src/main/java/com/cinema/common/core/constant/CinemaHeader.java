package com.cinema.common.core.constant;
public final class CinemaHeader {
    private CinemaHeader() {}
    public static final String TRACE_ID = "X-Trace-Id";
    public static final String USER_ID = "X-User-Id";
    public static final String USER_NAME = "X-User-Name";
    public static final String TENANT_ID = "X-Tenant-Id";
    public static final String GRAY_TAG = "x-gray-tag";
    public static final String INTERNAL = "X-Internal-Call";
    public static final String IDEMPOTENT = "X-Idempotent-Key";
}
