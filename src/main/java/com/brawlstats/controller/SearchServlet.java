package com.brawlstats.controller;

import com.brawlstats.model.Player;
import com.brawlstats.service.PlayerService;
import com.brawlstats.service.RecentService;
import com.brawlstats.util.Tags;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

/** GET /api/search?tag=#ABC — поиск с главной: БД -> Brawl API, плюс запись в «недавние». */
@WebServlet("/api/search")
public class SearchServlet extends ApiServlet {
    private final PlayerService players = PlayerService.get();
    private final RecentService recent = new RecentService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        respond(resp, () -> {
            String tag = Tags.normalize(req.getParameter("tag"));
            Player p = players.openPlayer(tag, req.getRemoteAddr());
            recent.record(req, resp, tag);
            return Map.of("player", p);
        });
    }
}
