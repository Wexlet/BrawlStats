package com.brawlstats.controller;

import com.brawlstats.model.Player;
import com.brawlstats.service.PlayerService;
import com.brawlstats.util.Tags;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/player")
public class PlayerPageServlet extends HttpServlet {
    private final PlayerService players = PlayerService.get();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String tag = Tags.normalize(req.getParameter("tag"));
        Player p = players.openPlayer(tag, req.getRemoteAddr());
        req.setAttribute("player", p);
        req.getRequestDispatcher("/WEB-INF/template/player.jsp").forward(req, resp);
    }
}