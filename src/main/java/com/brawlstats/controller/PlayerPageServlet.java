package com.brawlstats.controller;

import com.brawlstats.exception.AppException;
import com.brawlstats.model.Player;
import com.brawlstats.service.PlayerService;
import com.brawlstats.service.RecentService;
import com.brawlstats.util.Tags;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/player")
public class PlayerPageServlet extends HttpServlet {
    private PlayerService players;
    private RecentService recent;

    @Override
    public void init() {
        players = (PlayerService) getServletContext().getAttribute("playerService");
        recent = (RecentService) getServletContext().getAttribute("recentService");
        if (players == null || recent == null) {
            throw new IllegalStateException("Сервисы не зарегистрированы в AppInitializer");
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            String tag = Tags.normalize(req.getParameter("tag"));
            Player p = players.openPlayer(tag, req.getRemoteAddr());
            req.setAttribute("player", p);
            recent.record(req, resp, tag);
        } catch (AppException e) {
            req.setAttribute("error", e.getMessage());
        } catch (Exception e) {
            req.setAttribute("error", "Не удалось загрузить игрока. Попробуйте позже.");
        }
        req.getRequestDispatcher("/WEB-INF/template/player.jsp").forward(req, resp);
    }
}