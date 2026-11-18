package com.brawlstats.controller;

import com.brawlstats.service.PlayerService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/player/refresh")
public class PlayerRefreshServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String tag = req.getParameter("tag");
        if (tag != null && !tag.isBlank()) {
            try {
                PlayerService.get().refresh(tag.replace("#", ""));
            } catch (Exception e) {
            }
        }
        resp.sendRedirect(req.getContextPath() + "/player?tag=" + tag);
    }
}