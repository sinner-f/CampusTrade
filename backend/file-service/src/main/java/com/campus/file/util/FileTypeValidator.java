package com.campus.file.util;

import com.campus.common.exception.BusinessException;
import com.campus.common.result.ResultCode;
import java.util.Map;
import org.springframework.util.StringUtils;

public final class FileTypeValidator {
    private static final Map<String, String> ALLOWED = Map.of(
        "jpg", "image/jpeg",
        "jpeg", "image/jpeg",
        "png", "image/png",
        "webp", "image/webp"
    );

    private FileTypeValidator() {
    }

    public static String validateImage(String originalName, String contentType) {
        String extension = FileNameUtils.extensionOf(originalName);
        String expectedMime = ALLOWED.get(extension);
        if (expectedMime == null || !StringUtils.hasText(contentType) || !expectedMime.equalsIgnoreCase(contentType)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "文件类型不支持或扩展名与 MIME 不匹配");
        }
        return "jpeg".equals(extension) ? "jpg" : extension;
    }
}
