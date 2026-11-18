package com.brawlstats.controller;

import com.brawlstats.service.RecentService;
import com.brawlstats.util.Tags;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** DELETE: убрать игрока из отслеживаемых. */
@WebServlet("/delete-player")
public class DeletePlayerServlet extends HttpServlet {
    private final RecentService recent = new RecentService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            String tag = Tags.normalize(req.getParameter("tag"));
            if (Tags.isValid(tag)) {
                recent.remove(req, resp, tag);
            }
        } catch (com.brawlstats.exception.AppException ignored) {
        }
        resp.sendRedirect(req.getContextPath() + "/index");
    }
}