package com.brawlstats.controller.action;

import com.brawlstats.exception.AppException;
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
    private RecentService recent;

    @Override
    public void init() {
        recent = (RecentService) getServletContext().getAttribute("recentService");
        if (recent == null) throw new IllegalStateException("recentService не зарегистрирован");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long userId = Sessions.userId(req);
        if (userId != null) {
            try {
                String tag = Tags.normalize(req.getParameter("tag"));
                recent.updateNote(userId, tag, req.getParameter("note"));
            } catch (AppException e) {
            }
        }
        resp.sendRedirect(req.getContextPath() + "/index");
    }
}