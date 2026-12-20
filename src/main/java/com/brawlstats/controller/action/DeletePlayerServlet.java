package com.brawlstats.controller.action;

import com.brawlstats.exception.AppException;
import com.brawlstats.service.RecentService;
import com.brawlstats.util.Tags;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/delete-player")
public class DeletePlayerServlet extends HttpServlet {
    private RecentService recent;

    @Override
    public void init() {
        recent = (RecentService) getServletContext().getAttribute("recentService");
        if (recent == null) throw new IllegalStateException("recentService не зарегистрирован");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            String tag = Tags.normalize(req.getParameter("tag"));
            recent.remove(req, resp, tag);
        } catch (AppException ignored) {
        }
        resp.sendRedirect(req.getContextPath() + "/index");
    }
}