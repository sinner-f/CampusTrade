package com.campus.ai.controller;

import com.campus.common.exception.BusinessException;
import com.campus.common.result.Result;
import com.campus.common.result.ResultCode;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

class AiExceptionHandlerTest {
    @Test
    void businessExceptionUsesHttpStatusMatchingResultCode() {
        AiExceptionHandler handler = new AiExceptionHandler();

        ResponseEntity<Result<Void>> response = handler.handleBusiness(
            new BusinessException(ResultCode.BAD_REQUEST, "参数错误")
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCode()).isEqualTo(400);
    }
}
