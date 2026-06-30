package com.campus.common.exception;

import com.campus.common.result.ResultCode;

public class BusinessException extends RuntimeException {
    private final int code;

    public BusinessException(ResultCode resultCode, String message) {
        super(message);
        this.code = resultCode.getCode();
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}

