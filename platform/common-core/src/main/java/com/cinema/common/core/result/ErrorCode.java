package com.cinema.common.core.result;

import lombok.Getter;

@Getter
public enum ErrorCode {
    SUCCESS(200, "OK"),
    BAD_REQUEST(400, "参数错误"),
    UNAUTHORIZED(401, "未认证"),
    FORBIDDEN(403, "无权限"),
    NOT_FOUND(404, "资源不存在"),
    TOO_MANY_REQUESTS(429, "请求过于频繁"),
    INTERNAL_ERROR(500, "服务器内部错误"),
    SERVICE_UNAVAILABLE(503, "服务暂不可用"),

    PARAM_INVALID(100001, "参数校验失败"),
    DATA_NOT_FOUND(100002, "数据不存在"),
    DATA_DUPLICATE(100003, "数据重复"),
    CONCURRENT_ERROR(100004, "并发冲突"),
    IDEMPOTENT_ERROR(100005, "重复请求"),
    RPC_ERROR(100006, "远程调用失败"),
    DB_ERROR(100007, "数据库操作失败"),
    CACHE_ERROR(100008, "缓存操作失败"),

    GATEWAY_JWT_INVALID(101001, "Token 无效"),
    GATEWAY_JWT_EXPIRED(101002, "Token 已过期"),
    GATEWAY_SIGNATURE_INVALID(101003, "签名无效"),
    GATEWAY_RATE_LIMIT(101006, "网关限流"),

    AUTH_USER_NOT_EXIST(102001, "用户不存在"),
    AUTH_PASSWORD_WRONG(102002, "密码错误"),
    AUTH_ACCOUNT_LOCKED(102003, "账号已锁定,请30分钟后再试"),
    AUTH_LOGIN_FAIL_TOO_MANY(102004, "登录失败次数过多"),
    AUTH_CAPTCHA_WRONG(102005, "验证码错误"),
    AUTH_SMS_CODE_WRONG(102006, "短信验证码错误"),
    AUTH_SMS_CODE_EXPIRED(102007, "短信验证码已过期"),
    AUTH_TOKEN_REFRESH_EXPIRED(102008, "RefreshToken 失效"),
    AUTH_PERMISSION_DENIED(102010, "权限不足"),

    USER_REGISTER_DUPLICATE(103001, "用户名已注册"),
    USER_PHONE_DUPLICATE(103002, "手机号已注册"),
    USER_NOT_EXIST(103003, "用户不存在"),
    USER_POINTS_NOT_ENOUGH(103004, "积分不足"),
    USER_BALANCE_NOT_ENOUGH(103005, "余额不足"),
    USER_VIP_EXPIRED(103006, "会员已过期"),

    CINEMA_NOT_EXIST(104001, "影院不存在"),
    CINEMA_HALL_NOT_EXIST(104002, "影厅不存在"),
    CINEMA_SEAT_NOT_EXIST(104003, "座位不存在"),

    MOVIE_NOT_EXIST(105001, "电影不存在"),
    MOVIE_OFF_SHELF(105002, "电影已下架"),
    MOVIE_CATEGORY_NOT_EXIST(105003, "电影分类不存在"),
    MOVIE_RATING_ALREADY(105004, "已经评分过了"),

    SCREENING_NOT_EXIST(106001, "场次不存在"),
    SCREENING_OFF_SHELF(106002, "场次已下架"),
    SCREENING_SOLD_OUT(106003, "场次已满座"),
    SCREENING_CONFLICT(106004, "该影厅此时段已有排片"),
    SCREENING_NOT_ON_SALE(106005, "场次未开售"),
    SCREENING_ALREADY_FINISHED(106006, "场次已结束"),
    SCREENING_SEAT_LOCK_FAILED(106007, "场次排片锁获取失败"),
    SCREENING_SEAT_SOLD(106008, "座位已售出"),
    SCREENING_SEAT_LOCK_CONFLICT(106009, "座位锁冲突,订单号重复"),

    ORDER_NOT_EXIST(107001, "订单不存在"),
    ORDER_ALREADY_PAID(107002, "订单已支付"),
    ORDER_ALREADY_TICKETED(107003, "订单已出票"),
    ORDER_ALREADY_REFUNDED(107004, "订单已退款"),
    ORDER_EXPIRED(107005, "订单已超时"),
    ORDER_STATUS_INVALID(107006, "订单状态非法"),
    ORDER_SEAT_NOT_RESERVED(107007, "座位未被锁定"),

    PAYMENT_NOT_EXIST(108001, "支付单不存在"),
    PAYMENT_ALREADY_PAID(108002, "支付单已支付"),
    PAYMENT_AMOUNT_MISMATCH(108003, "支付金额不匹配"),
    PAYMENT_SIGNATURE_INVALID(108004, "支付签名无效"),
    PAYMENT_CHANNEL_ERROR(108005, "第三方支付异常"),
    PAYMENT_REFUND_FAILED(108006, "退款失败"),

    TICKET_NOT_EXIST(109001, "票不存在"),
    TICKET_ALREADY_ISSUED(109002, "票已出票"),
    TICKET_ALREADY_REVOKED(109003, "票已作废"),
    TICKET_SEAT_ALREADY_SOLD(109004, "座位已售"),
    TICKET_SEAT_RESERVE_FAILED(109005, "座位锁定失败"),
    TICKET_SEAT_RELEASE_FAILED(109006, "座位释放失败"),
    TICKET_QR_INVALID(109007, "二维码无效"),

    SEARCH_QUERY_EMPTY(110001, "搜索词不能为空"),
    SEARCH_ES_ERROR(110002, "ES 查询失败"),

    NOTIFICATION_SEND_FAILED(111001, "通知发送失败"),
    NOTIFICATION_CHANNEL_UNAVAILABLE(111002, "通知通道不可用"),

    OPS_SERVICE_DOWN(112001, "服务不可用"),
    OPS_EMERGENCY_STOP(112003, "紧急停服触发");

    private final Integer code;
    private final String message;
    ErrorCode(Integer code, String message) { this.code = code; this.message = message; }
}
