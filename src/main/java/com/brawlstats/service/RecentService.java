package com.brawlstats.service;

import com.brawlstats.model.Player;
import com.brawlstats.repository.PlayerRepository;
import com.brawlstats.repository.UserRepository;
import com.brawlstats.util.Sessions;
import com.brawlstats.util.Tags;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

public class RecentService {
    private static final String COOKIE = "recent";
    private static final int MAX = 12;

    private final UserRepository users;
    private final PlayerRepository players;

    public RecentService(UserRepository users, PlayerRepository players) {
        this.users = users;
        this.players = players;
    }

    public void record(HttpServletRequest req, HttpServletResponse resp, String tag) {
        Long uid = Sessions.userId(req);
        if (uid != null) {
            users.userCheckedPlayer(uid, tag);
            return;
        }
        LinkedHashSet<String> tags = new LinkedHashSet<>();
        tags.add(tag);
        tags.addAll(readCookie(req));
        writeCookie(req, resp, tags.stream().limit(MAX).toList());
    }

    public List<Player> list(HttpServletRequest req) {
        Long uid = Sessions.userId(req);
        List<String> tags = uid != null ? users.listTags(uid, MAX) : readCookie(req);
        List<Player> result = players.findByTags(tags);

        if (uid != null && !result.isEmpty()) {
            Map<String, String> notes = users.notesByTags(uid,
                    result.stream().map(Player::getTag).toList());
            for (Player p : result) {
                p.setNote(notes.get(p.getTag()));
            }
        }
        return result;
    }

    public void remove(HttpServletRequest req, HttpServletResponse resp, String tag) {
        Long uid = Sessions.userId(req);
        if (uid != null) {
            users.removePlayer(uid, tag);
            return;
        }
        List<String> tags = new ArrayList<>(readCookie(req));
        tags.remove(tag);
        writeCookie(req, resp, tags);
    }

    public void updateNote(long userId, String tag, String note) {
        users.updateNote(userId, tag, note);
    }

    public void mergeCookieIntoAccount(HttpServletRequest req, long userId) {
        for (String tag : readCookie(req)) users.addIfPlayerExists(userId, tag);
    }

    private List<String> readCookie(HttpServletRequest req) {
        List<String> tags = new ArrayList<>();
        Cookie[] cookies = req.getCookies();
        if (cookies == null) return tags;
        for (Cookie c : cookies) {
            if (COOKIE.equals(c.getName()) && c.getValue() != null) {
                for (String part : c.getValue().split("-")) {
                    if (Tags.isValid(part) && !tags.contains(part)) tags.add(part);
                }
            }
        }
        return tags;
    }

    private void writeCookie(HttpServletRequest req, HttpServletResponse resp, List<String> tags) {
        Cookie c = new Cookie(COOKIE, String.join("-", tags));
        String ctx = req.getContextPath();
        c.setPath(ctx.isEmpty() ? "/" : ctx);
        c.setHttpOnly(true);
        c.setMaxAge(tags.isEmpty() ? 0 : 30 * 24 * 3600);
        resp.addCookie(c);
    }
}