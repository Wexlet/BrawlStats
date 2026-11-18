package com.brawlstats.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

public final class AppSettings {
    private static final Properties properties = new Properties();

    static {
        try (InputStream in = AppSettings.class.getClassLoader()
                .getResourceAsStream("app.properties")) {

            if (in == null) {
                throw new IllegalStateException(
                        "Файл app.properties не найден в resources"
                );
            }
            properties.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    public static String get(String key) {
        return properties.getProperty(key);
    }

    public static long getLong(String key) {
        return Long.parseLong(get(key));
    }
}
