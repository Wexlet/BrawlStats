package com.brawlstats.controller;

import com.brawlstats.exception.AppException;
import com.brawlstats.repository.PlayerRepository;
import com.brawlstats.util.Tags;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/winrate")
public class WinratePageServlet extends HttpServlet {
    private PlayerRepository players;

    @Override
    public void init() {
        players = (PlayerRepository) getServletContext().getAttribute("playerRepository");
        if (players == null) throw new IllegalStateException("playerRepository не зарегистрирован");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            String tag = Tags.normalize(req.getParameter("tag"));
            var opt = players.findByTag(tag);
            if (opt.isEmpty()) throw new AppException(404, "PLAYER_NOT_FOUND", "Игрок не найден");
            req.setAttribute("tag", tag);
            req.setAttribute("playerName", opt.get().getName());
        } catch (AppException e) {
            req.setAttribute("error", e.getMessage());
        }
        req.getRequestDispatcher("/WEB-INF/template/winrate.jsp").forward(req, resp);
    }
}