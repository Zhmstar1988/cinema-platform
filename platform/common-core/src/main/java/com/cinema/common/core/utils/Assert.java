package com.cinema.common.core.utils;
import com.cinema.common.core.exception.BizException;
import com.cinema.common.core.result.ErrorCode;
public final class Assert {
    private Assert() {}
    public static void notNull(Object obj, String msg) { if (obj == null) throw new BizException(msg); }
    public static void notNull(Object obj, ErrorCode ec) { if (obj == null) throw new BizException(ec); }
    public static void isTrue(boolean cond, String msg) { if (!cond) throw new BizException(msg); }
    public static void isTrue(boolean cond, ErrorCode ec) { if (!cond) throw new BizException(ec); }
    public static void isFalse(boolean cond, String msg) { if (cond) throw new BizException(msg); }
    public static void state(boolean cond, String msg) { if (!cond) throw new BizException(ErrorCode.ORDER_STATUS_INVALID.getCode(), msg); }
}
