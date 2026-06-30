package com.campus.common.result;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ResultContractTest {

    @Test
    void successUsesUnifiedApiEnvelope() {
        Result<String> result = Result.success("ok");

        assertThat(result.getCode()).isEqualTo(200);
        assertThat(result.getMessage()).isEqualTo("success");
        assertThat(result.getData()).isEqualTo("ok");
    }

    @Test
    void failUsesProvidedCodeAndMessage() {
        Result<Void> result = Result.fail(ResultCode.BAD_REQUEST, "invalid request");

        assertThat(result.getCode()).isEqualTo(400);
        assertThat(result.getMessage()).isEqualTo("invalid request");
        assertThat(result.getData()).isNull();
    }
}

