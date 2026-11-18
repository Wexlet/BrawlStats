package com.brawlstats.controller;

import com.brawlstats.model.Player;
import com.brawlstats.service.PlayerService;
import com.brawlstats.util.Tags;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

@WebServlet("/api/player")
public class PlayerServlet extends ApiServlet {
    private final PlayerService players = PlayerService.get();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        respond(resp, () -> {
            String tag = Tags.normalize(req.getParameter("tag"));
            Player p = players.openPlayer(tag, req.getRemoteAddr());
            return Map.of("player", p);
        });
    }
}