package com.brawlstats.controller;

import com.brawlstats.exception.AppException;
import com.brawlstats.util.Json;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;


public abstract class ApiServlet extends HttpServlet {
    private static final Logger LOG = Logger.getLogger(ApiServlet.class.getName());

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
            LOG.log(Level.SEVERE, "Необработанная ошибка", e);
            status = 500;
            body = Map.of("error", Map.of("code", "INTERNAL", "message", "Внутренняя ошибка сервера"));
        }
        resp.setStatus(status);
        resp.getWriter().write(Json.MAPPER.writeValueAsString(body));
    }

    protected JsonNode readJson(HttpServletRequest req) {
        String ct = req.getContentType();
        if (ct == null || !ct.toLowerCase().startsWith("application/json")) {
            throw new AppException(415, "BAD_CONTENT_TYPE", "Ожидается application/json");
        }
        try {
            req.setCharacterEncoding("UTF-8");
            return Json.MAPPER.readTree(req.getReader());
        } catch (IOException e) {
            throw new AppException(400, "BAD_JSON", "Некорректный JSON");
        }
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
