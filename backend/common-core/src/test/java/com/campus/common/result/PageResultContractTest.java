package com.campus.common.result;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class PageResultContractTest {

    @Test
    void createsPageEnvelopeWithCalculatedPages() {
        PageResult<String> page = PageResult.of(List.of("a", "b"), 2, 2, 5);

        assertThat(page.getRecords()).containsExactly("a", "b");
        assertThat(page.getPage()).isEqualTo(2);
        assertThat(page.getSize()).isEqualTo(2);
        assertThat(page.getTotal()).isEqualTo(5);
        assertThat(page.getPages()).isEqualTo(3);
    }

    @Test
    void treatsZeroSizeAsZeroPages() {
        PageResult<String> page = PageResult.of(List.of(), 1, 0, 5);

        assertThat(page.getPages()).isZero();
    }
}

