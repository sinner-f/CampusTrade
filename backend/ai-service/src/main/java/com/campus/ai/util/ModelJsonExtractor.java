package com.campus.ai.util;

import com.campus.ai.client.DeepSeekClientException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ModelJsonExtractor {
    private static final Pattern JSON_CODE_BLOCK = Pattern.compile("(?s)```(?:json|JSON)?\\s*(\\{.*?})\\s*```");

    private ModelJsonExtractor() {}

    public static String extract(String text, String errorMessage) {
        if (text == null || text.isBlank()) {
            throw new DeepSeekClientException(errorMessage);
        }
        Matcher matcher = JSON_CODE_BLOCK.matcher(text);
        if (matcher.find()) {
            return matcher.group(1);
        }
        int start = text.indexOf('{');
        int end = text.lastIndexOf('}');
        if (start < 0 || end <= start) {
            throw new DeepSeekClientException(errorMessage);
        }
        return text.substring(start, end + 1);
    }
}
