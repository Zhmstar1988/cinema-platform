package com.cinema.common.core.result;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result<T> implements Serializable {
    private Integer code;
    private String message;
    private T data;
    private Long timestamp = System.currentTimeMillis();

    /** 3-arg convenience constructor (timestamp defaults to now) */
    public Result(Integer code, String message, T data) {
        this.code = code; this.message = message; this.data = data;
        this.timestamp = System.currentTimeMillis();
    }

    public static <T> Result<T> ok() { return new Result<>(ErrorCode.SUCCESS.getCode(), ErrorCode.SUCCESS.getMessage(), null); }
    public static <T> Result<T> ok(T data) { return new Result<>(ErrorCode.SUCCESS.getCode(), ErrorCode.SUCCESS.getMessage(), data); }
    public static <T> Result<T> success() { return Result.ok(); }
    public static <T> Result<T> success(T data) { return Result.ok(data); }
    public static <T> Result<T> fail(ErrorCode ec) { return new Result<>(ec.getCode(), ec.getMessage(), null); }
    public static <T> Result<T> fail(Integer code, String msg) { return new Result<>(code, msg, null); }
    public static <T> Result<T> fail(String msg) { return new Result<>(500, msg, null); }

    public boolean isSuccess() { return ErrorCode.SUCCESS.getCode().equals(code); }
}
