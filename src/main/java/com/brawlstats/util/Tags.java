package com.brawlstats.util;

import com.brawlstats.exception.AppException;

import java.util.Locale;
import java.util.regex.Pattern;

public final class Tags {
    private static final Pattern pattern = Pattern.compile("^[a-zA-Z0-9]+$");

    private Tags() {}

    public static boolean isValid(String tag) {
        return tag != null && pattern.matcher(tag).matches();
    }

    public static String normalize(String raw) {
        if (raw == null) throw invalid();
        String tag = raw.trim().toUpperCase().replace("#", "");
        if (!isValid(tag)) throw invalid();
        return tag;
    }

    private static AppException invalid() {
        return new AppException(400, "INVALID_TAG",
                "Некорректный тег.");
    }
}
