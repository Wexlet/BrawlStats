package com.brawlstats.controller.api;

import com.brawlstats.controller.ApiServlet;
import com.brawlstats.exception.AppException;
import com.brawlstats.model.BattleFilter;
import com.brawlstats.repository.BattleRepository;
import com.brawlstats.repository.PlayerRepository;
import com.brawlstats.util.Tags;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@WebServlet("/api/battles")
public class BattlesServlet extends ApiServlet {
    private BattleRepository battles;
    private PlayerRepository players;

    @Override
    public void init() {
        battles = (BattleRepository) getServletContext().getAttribute("battleRepository");
        players = (PlayerRepository) getServletContext().getAttribute("playerRepository");
        if (battles == null || players == null) {
            throw new IllegalStateException("Репозитории не зарегистрированы в AppInitializer");
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        respond(resp, () -> {
            String tag = Tags.normalize(req.getParameter("tag"));
            if (players.findByTag(tag).isEmpty()) {
                throw new AppException(404, "PLAYER_NOT_FOUND", "Игрок не найден");
            }
            int limit = intParam(req, "limit", 200, 1, 1000);
            BattleFilter filter = new BattleFilter(List.of(), List.of(), List.of(), null, limit);
            return Map.of("battles", battles.find(tag, filter));
        });
    }
}