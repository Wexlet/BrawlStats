package com.brawlstats.controller;

import com.brawlstats.exception.AppException;
import com.brawlstats.util.Json;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public abstract class ApiServlet extends HttpServlet {
    private static final Logger log = LogManager.getLogger(ApiServlet.class);

    @FunctionalInterface
    protected interface Handler {
        Object handle() throws Exception;
    }

    protected void respond(HttpServletResponse resp, Handler handler) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.setHeader("Cache-Control", "no-store");

        int status = 200;
        Object body;
        try {
            body = handler.handle();
        } catch (AppException e) {
            status = e.getStatus();
            body = Map.of("error", Map.of("code", e.getCode(), "message", e.getMessage()));
        } catch (Exception e) {
            log.error("Необработанная ошибка", e);
            status = 500;
            body = Map.of("error", Map.of("code", "INTERNAL", "message", "Внутренняя ошибка сервера"));
        }
        resp.setStatus(status);
        resp.getWriter().write(Json.mapper.writeValueAsString(body));
    }

    protected int intParam(HttpServletRequest req, String name, int def, int min, int max) {
        String v = req.getParameter(name);
        if (v == null || v.isBlank()) return def;
        try {
            return Math.max(min, Math.min(max, Integer.parseInt(v.trim())));
        } catch (NumberFormatException e) {
            return def;
        }
    }

    protected List<String> csv(HttpServletRequest req, String name) {
        List<String> out = new ArrayList<>();
        String v = req.getParameter(name);
        if (v == null || v.isBlank()) return out;
        for (String s : v.split(",")) {
            if (!s.isBlank() && out.size() < 50) out.add(s.trim());
        }
        return out;
    }
}