package com.campus.file.util;

import java.util.Locale;
import java.util.UUID;
import org.springframework.util.StringUtils;

public final class FileNameUtils {
    private FileNameUtils() {
    }

    public static String extensionOf(String originalName) {
        if (!StringUtils.hasText(originalName)) {
            return "";
        }
        String name = originalName.replace('\\', '/');
        int slash = name.lastIndexOf('/');
        if (slash >= 0) {
            name = name.substring(slash + 1);
        }
        int dot = name.lastIndexOf('.');
        if (dot < 0 || dot == name.length() - 1) {
            return "";
        }
        return name.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    public static String uuidName(String extension) {
        return UUID.randomUUID() + "." + extension.toLowerCase(Locale.ROOT);
    }
}
