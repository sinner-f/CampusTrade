package com.campus.file.util;

import com.campus.common.exception.BusinessException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FileTypeValidatorTest {
    @Test
    void acceptsSupportedImageExtensionAndMime() {
        FileTypeValidator.validateImage("desk.webp", "image/webp");
    }

    @Test
    void rejectsExtensionMimeMismatch() {
        assertThatThrownBy(() -> FileTypeValidator.validateImage("desk.png", "image/jpeg"))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("文件类型");
    }

    @Test
    void rejectsUnsupportedExtension() {
        assertThatThrownBy(() -> FileTypeValidator.validateImage("desk.gif", "image/gif"))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("文件类型");
    }
}
