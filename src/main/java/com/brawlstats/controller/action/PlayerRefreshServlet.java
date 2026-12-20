package com.brawlstats.controller.action;

import com.brawlstats.exception.AppException;
import com.brawlstats.service.PlayerService;
import com.brawlstats.util.Tags;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;

@WebServlet("/player/refresh")
public class PlayerRefreshServlet extends HttpServlet {
    private PlayerService players;

    @Override
    public void init() {
        players = (PlayerService) getServletContext().getAttribute("playerService");
        if (players == null) throw new IllegalStateException("playerService не зарегистрирован");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            String tag = Tags.normalize(req.getParameter("tag"));
            players.refresh(tag);
            resp.sendRedirect(req.getContextPath() + "/player?tag=" + tag);
        } catch (AppException e) {
            resp.sendRedirect(req.getContextPath() + "/player?tag=" + req.getParameter("tag"));
        }
    }
}