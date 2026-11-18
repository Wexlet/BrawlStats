package com.brawlstats.controller;

import com.brawlstats.service.RecentService;
import com.brawlstats.util.Sessions;
import com.brawlstats.util.Tags;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

@WebServlet("/api/recent")
public class RecentServlet extends ApiServlet {
    private final RecentService recent = new RecentService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        respond(resp, () -> Map.of(
                "players", recent.list(req),
                "loggedIn", Sessions.userId(req) != null));
    }

}