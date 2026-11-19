package com.brawlstats.controller;

import com.brawlstats.service.RecentService;
import com.brawlstats.util.Sessions;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet({"", "/index"})
public class IndexPageServlet extends HttpServlet {
    private RecentService recent;

    @Override
    public void init() {
        recent = (RecentService) getServletContext().getAttribute("recentService");
        if (recent == null) throw new IllegalStateException("recentService не зарегистрирован");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("loggedIn", Sessions.userId(req) != null);
        req.setAttribute("username", Sessions.username(req));
        req.setAttribute("recentPlayers", recent.list(req));
        req.getRequestDispatcher("/WEB-INF/template/index.jsp").forward(req, resp);
    }
}