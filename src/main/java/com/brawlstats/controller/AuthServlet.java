package com.brawlstats.controller;

import com.brawlstats.exception.AppException;
import com.brawlstats.model.User;
import com.brawlstats.service.AuthService;
import com.brawlstats.service.RecentService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/auth")
public class AuthServlet extends HttpServlet {
    private AuthService auth;
    private RecentService recent;

    @Override
    public void init() {
        auth = (AuthService) getServletContext().getAttribute("authService");
        recent = (RecentService) getServletContext().getAttribute("recentService");
        if (auth == null || recent == null) {
            throw new IllegalStateException("Сервисы не зарегистрированы в AppInitializer");
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String mode = req.getParameter("mode");
        req.setAttribute("mode", "register".equals(mode) ? "register" : "login");
        Object err = req.getSession().getAttribute("authError");
        if (err != null) {
            req.setAttribute("error", err.toString());
            req.getSession().removeAttribute("authError");
        }
        req.getRequestDispatcher("/WEB-INF/template/auth.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        boolean register = "register".equals(req.getParameter("mode"));
        try {
            User u = register
                    ? auth.register(req.getParameter("username"), req.getParameter("password"))
                    : auth.login(req.getParameter("username"), req.getParameter("password"));
            startSession(req, u);
            resp.sendRedirect(req.getContextPath() + "/index");
        } catch (AppException e) {
            req.getSession(true).setAttribute("authError", e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/auth?mode=" + (register ? "register" : "login"));
        }
    }

    private void startSession(HttpServletRequest req, User u) {
        HttpSession old = req.getSession(false);
        if (old != null) old.invalidate();
        HttpSession s = req.getSession(true);
        s.setAttribute("userId", u.getId());
        s.setAttribute("username", u.getUsername());
        recent.mergeCookieIntoAccount(req, u.getId());
    }
}