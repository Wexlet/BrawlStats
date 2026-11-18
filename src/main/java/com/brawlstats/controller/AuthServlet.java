package com.brawlstats.controller;

import com.brawlstats.exception.AppException;
import com.brawlstats.model.User;
import com.brawlstats.service.AuthService;
import com.brawlstats.service.RecentService;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Map;

@WebServlet("/api/auth/*")
public class AuthServlet extends ApiServlet {
    private final AuthService auth = new AuthService();
    private final RecentService recent = new RecentService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        respond(resp, () -> {
            if (!"/me".equals(req.getPathInfo())) throw new AppException(404, "NOT_FOUND", "Не найдено");
            HttpSession s = req.getSession(false);
            if (s != null && s.getAttribute("userId") != null) {
                return Map.of("loggedIn", true, "username", String.valueOf(s.getAttribute("username")));
            }
            return Map.of("loggedIn", false);
        });
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        respond(resp, () -> {
            String path = req.getPathInfo() == null ? "" : req.getPathInfo();
            switch (path) {
                case "/register": {
                    JsonNode body = readJson(req);
                    User u = auth.register(body.path("username").asText(""), body.path("password").asText(""));
                    startSession(req, u);
                    return Map.of("ok", true, "username", u.getUsername());
                }
                case "/login": {
                    JsonNode body = readJson(req);
                    User u = auth.login(body.path("username").asText(""), body.path("password").asText(""));
                    startSession(req, u);
                    return Map.of("ok", true, "username", u.getUsername());
                }
                case "/logout": {
                    HttpSession s = req.getSession(false);
                    if (s != null) s.invalidate();
                    return Map.of("ok", true);
                }
                default:
                    throw new AppException(404, "NOT_FOUND", "Не найдено");
            }
        });
    }

    private void startSession(HttpServletRequest req, User u) {
        HttpSession old = req.getSession(false);
        if (old != null) old.invalidate();
        HttpSession s = req.getSession(true);
        s.setAttribute("userId", u.getId());
        s.setAttribute("username", u.getUsername());
        recent.mergeCookieIntoAccount(req, u.getId());
    }
}
