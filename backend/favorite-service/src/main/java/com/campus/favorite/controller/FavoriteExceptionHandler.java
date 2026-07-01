package com.campus.favorite.controller;

import com.campus.common.exception.BusinessException;
import com.campus.common.result.Result;
import com.campus.common.result.ResultCode;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class FavoriteExceptionHandler {
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Result<Void>> business(BusinessException exception) {
        return ResponseEntity.status(toStatus(exception.getCode()))
            .body(Result.fail(exception.getCode(), exception.getMessage()));
    }

    private HttpStatus toStatus(int code) {
        if (code == ResultCode.UNAUTHORIZED.getCode()) return HttpStatus.UNAUTHORIZED;
        if (code == ResultCode.FORBIDDEN.getCode()) return HttpStatus.FORBIDDEN;
        if (code == ResultCode.NOT_FOUND.getCode()) return HttpStatus.NOT_FOUND;
        if (code == ResultCode.CONFLICT.getCode()) return HttpStatus.CONFLICT;
        if (code == ResultCode.EXTERNAL_SERVICE_ERROR.getCode()) return HttpStatus.BAD_GATEWAY;
        return HttpStatus.BAD_REQUEST;
    }
}
