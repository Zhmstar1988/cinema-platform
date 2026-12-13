package com.cinema.common.core.exception;
import com.cinema.common.core.result.ErrorCode;
import lombok.Getter;

@Getter
public class BizException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    private final Integer code;
    private final String message;
    public BizException(ErrorCode ec) { super(ec.getMessage()); this.code = ec.getCode(); this.message = ec.getMessage(); }
    public BizException(Integer code, String msg) { super(msg); this.code = code; this.message = msg; }
    public BizException(String msg) { super(msg); this.code = 500; this.message = msg; }
}
