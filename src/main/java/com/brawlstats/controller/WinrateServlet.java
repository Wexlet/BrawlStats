package com.brawlstats.controller;

import com.brawlstats.exception.AppException;
import com.brawlstats.model.BattleFilter;
import com.brawlstats.repository.BattleRepository;
import com.brawlstats.repository.PlayerRepository;
import com.brawlstats.service.WinrateService;
import com.brawlstats.util.Tags;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDateTime;

@WebServlet("/api/winrate/*")
public class WinrateServlet extends ApiServlet {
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
            if ("/options".equals(req.getPathInfo())) {
                return battles.getFilterOptions(tag);
            }
            int days = intParam(req, "days", 0, 0, 3650);
            LocalDateTime since = days > 0 ? LocalDateTime.now().minusDays(days) : null;

            BattleFilter filter = new BattleFilter(
                    csv(req, "types"),
                    csv(req, "modes"),
                    csv(req, "brawlers"),
                    since,
                    5000
            );

            int soloRank = intParam(req, "soloRank", 1, 1, 10);
            int duoRank = intParam(req, "duoRank", 1, 1, 5);
            return WinrateService.compute(battles.find(tag, filter), soloRank, duoRank);
        });
    }
}