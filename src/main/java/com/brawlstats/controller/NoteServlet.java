package com.brawlstats.controller;

import com.brawlstats.service.RecentService;
import com.brawlstats.util.Sessions;
import com.brawlstats.util.Tags;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/note")
public class NoteServlet extends HttpServlet {
    private final RecentService recent = new RecentService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long userId = Sessions.userId(req);
        String note = req.getParameter("note");
        try {
            String tag = Tags.normalize(req.getParameter("tag"));
            if (userId != null && Tags.isValid(tag)) {
                recent.updateNote(userId, tag, note);
            }
        } catch (com.brawlstats.exception.AppException ignored) {
        }
        resp.sendRedirect(req.getContextPath() + "/index");
    }
}