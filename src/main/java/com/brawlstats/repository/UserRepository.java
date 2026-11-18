package com.brawlstats.repository;

import com.brawlstats.config.Database;
import com.brawlstats.exception.AppException;
import com.brawlstats.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserRepository {

    public long addUser(String username, String passwordHash) {
        String sql = "INSERT INTO users (username, password_hash) VALUES (?, ?) RETURNING id";
        try (Connection connection = Database.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, passwordHash);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new AppException(409, "USERNAME_TAKEN", "Такой логин уже занят");
            }
            throw Database.error(e);
        }
    }

    public User findByUsername(String username) {
        String sql = "SELECT id, username, password_hash FROM users WHERE LOWER(username) = LOWER(?)";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(rs.getLong("id"), rs.getString("username"), rs.getString("password_hash"));
                }
                return null;
            }
        } catch (SQLException e) {
            throw Database.error(e);
        }
    }

    public void userCheckedPlayer(long userId, String tag) {
        String sql = "INSERT INTO user_players (user_id, player_tag) VALUES (?, ?) "
                + "ON CONFLICT (user_id, player_tag) DO UPDATE SET last_viewed = NOW()";
        exec(sql, userId, tag);
    }

    public void addIfPlayerExists(long userId, String tag) {
        String sql = "INSERT INTO user_players (user_id, player_tag) SELECT ?, tag FROM players WHERE tag = ? "
                + "ON CONFLICT DO NOTHING";
        exec(sql, userId, tag);
    }

    /** UPDATE: заметка к отслеживаемому игроку. */
    public void updateNote(long userId, String tag, String note) {
        String sql = "UPDATE user_players SET note = ? WHERE user_id = ? AND player_tag = ?";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (note == null || note.isBlank()) {
                ps.setNull(1, java.sql.Types.VARCHAR);
            } else {
                ps.setString(1, note.trim());
            }
            ps.setLong(2, userId);
            ps.setString(3, tag);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw Database.error(e);
        }
    }

    /** DELETE: убрать игрока из отслеживаемых. */
    public void removePlayer(long userId, String tag) {
        exec("DELETE FROM user_players WHERE user_id = ? AND player_tag = ?", userId, tag);
    }

    public List<String> listTags(long userId, int limit) {
        String sql = "SELECT player_tag FROM user_players WHERE user_id = ? ORDER BY last_viewed DESC LIMIT ?";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setInt(2, limit);
            List<String> tags = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) tags.add(rs.getString(1));
            }
            return tags;
        } catch (SQLException e) {
            throw Database.error(e);
        }
    }

    /** READ: заметки по списку тегов (для отображения в «недавних»). */
    public java.util.Map<String, String> notesByTags(long userId, List<String> tags) {
        java.util.Map<String, String> out = new java.util.HashMap<>();
        if (tags.isEmpty()) return out;
        String sql = "SELECT player_tag, note FROM user_players WHERE user_id = ? AND player_tag = ANY(?)";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setArray(2, con.createArrayOf("text", tags.toArray()));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String note = rs.getString("note");
                    if (note != null && !note.isBlank()) out.put(rs.getString("player_tag"), note);
                }
            }
            return out;
        } catch (SQLException e) {
            throw Database.error(e);
        }
    }

    private void exec(String sql, long userId, String tag) {
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setString(2, tag);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw Database.error(e);
        }
    }
}