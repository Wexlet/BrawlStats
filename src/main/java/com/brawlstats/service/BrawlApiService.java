package com.brawlstats.service;

import com.brawlstats.config.AppSettings;
import com.brawlstats.exception.AppException;
import com.brawlstats.util.Json;
import com.fasterxml.jackson.databind.JsonNode;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class BrawlApiService {
    private static final Logger LOG = LogManager.getLogger(BrawlApiService.class);

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private final String baseUrl = AppSettings.get("brawl.base-url");
    private final String token = AppSettings.get("brawl.token");
    private final long minIntervalMs = AppSettings.getLong("brawl.min-interval-ms");

    private long lastCallAt = 0;
    private volatile long pausedUntil = 0;

    public BrawlApiService() {}

    public boolean isPaused() {
        return System.currentTimeMillis() < pausedUntil;
    }

    public JsonNode fetchPlayer(String tag) {
        return get("/players/%23" + tag);
    }

    public JsonNode fetchBattleLog(String tag) {
        return get("/players/%23" + tag + "/battlelog").path("items");
    }

    private synchronized void throttle() {
        long wait = lastCallAt + minIntervalMs - System.currentTimeMillis();
        if (wait > 0) {
            try {
                Thread.sleep(wait);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new AppException(503, "API_BUSY", "Сервер перегружен, попробуйте ещё раз");
            }
        }
        lastCallAt = System.currentTimeMillis();
    }

    private JsonNode get(String path) {
        if (token == null || token.isBlank()) {
            throw new AppException(500, "NO_TOKEN", "На сервере не настроен токен Brawl Stars API");
        }
        if (isPaused()) {
            throw new AppException(503, "API_BUSY", "Brawl Stars API просит подождать, попробуйте через минуту");
        }
        throttle();

        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + path))
                .timeout(Duration.ofSeconds(10))
                .header("Authorization", "Bearer " + token)
                .header("Accept", "application/json")
                .GET()
                .build();
        try {
            HttpResponse<String> r = http.send(request, HttpResponse.BodyHandlers.ofString());
            switch (r.statusCode()) {
                case 200:
                    return Json.mapper.readTree(r.body());
                case 404:
                    throw new AppException(404, "PLAYER_NOT_FOUND", "Игрок с таким тегом не найден");
                case 429:
                    long seconds = r.headers().firstValue("Retry-After")
                            .map(BrawlApiService::parseSeconds).orElse(30L);
                    pausedUntil = System.currentTimeMillis() + seconds * 1000;
                    LOG.warn("Brawl API вернул 429, пауза {} с", seconds);
                    throw new AppException(503, "API_BUSY", "Попробуйте через время");
                default:
                    LOG.warn("Brawl API ответил {}: {}", r.statusCode(), r.body());
                    throw new AppException(502, "API_ERROR", "Ошибка BrawlStarsAPI " + r.statusCode());
            }
        } catch (IOException e) {
            throw new AppException(502, "API_UNAVAILABLE", "Не удалось связаться с Brawl Stars API", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AppException(503, "API_BUSY", "Запрос прерван");
        }
    }

    private static long parseSeconds(String s) {
        try {
            return Math.max(1, Math.min(600, Long.parseLong(s.trim())));
        } catch (NumberFormatException e) {
            return 30;
        }
    }
}