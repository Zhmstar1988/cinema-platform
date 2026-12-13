package com.cinema.common.core.context;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
@Slf4j @Data
public class CinemaContext {
    private static final ThreadLocal<CinemaContext> HOLDER = new ThreadLocal<>();
    private Long userId;
    private String username;
    private String role;
    private String traceId;
    private String grayTag;
    private Long tenantId;
    private Boolean internalCall = false;
    public static CinemaContext get() {
        CinemaContext ctx = HOLDER.get();
        if (ctx == null) { ctx = new CinemaContext(); HOLDER.set(ctx); }
        return ctx;
    }
    public static void set(CinemaContext ctx) { HOLDER.set(ctx); }
    public static void clear() { HOLDER.remove(); }
    public static Long getUserId() { CinemaContext c = HOLDER.get(); return c == null ? null : c.getUserId(); }
    public static String getTraceId() { CinemaContext c = HOLDER.get(); return c == null ? null : c.getTraceId(); }
}
