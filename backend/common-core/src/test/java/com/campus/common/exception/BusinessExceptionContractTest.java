package com.campus.common.exception;

import static org.assertj.core.api.Assertions.assertThat;

import com.campus.common.result.ResultCode;
import org.junit.jupiter.api.Test;

class BusinessExceptionContractTest {

    @Test
    void carriesResultCodeAndMessage() {
        BusinessException exception = new BusinessException(ResultCode.CONFLICT, "duplicate");

        assertThat(exception.getCode()).isEqualTo(409);
        assertThat(exception.getMessage()).isEqualTo("duplicate");
    }
}

