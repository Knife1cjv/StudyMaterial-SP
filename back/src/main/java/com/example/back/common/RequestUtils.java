package com.example.back.common;

import java.util.Map;

public final class RequestUtils {

    private RequestUtils() {
    }

    public static Integer getInteger(Map<String, Object> form, String key) {
        if (form == null) {
            return null;
        }
        Object value = form.get(key);
        if (value == null) {
            return null;
        }
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        if (value instanceof String && !((String) value).isEmpty()) {
            return Integer.parseInt((String) value);
        }
        return null;
    }

    public static String getString(Map<String, Object> form, String key) {
        if (form == null) {
            return null;
        }
        Object value = form.get(key);
        return value != null ? String.valueOf(value) : null;
    }
}
