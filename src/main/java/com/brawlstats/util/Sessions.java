package com.brawlstats.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

public final class Sessions {
    private Sessions() {}

    public static Long userId(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        if (s == null) return null;
        Object id = s.getAttribute("userId");
        return (Long) id;
    }

    public static String username(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return null;
        }
        Object userObj = session.getAttribute("username");
        return (userObj != null) ? userObj.toString() : null;
    }
}