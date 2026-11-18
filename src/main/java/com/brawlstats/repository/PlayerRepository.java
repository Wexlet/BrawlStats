package com.brawlstats.repository;

import com.brawlstats.config.Database;
import com.brawlstats.model.Player;

import java.sql.Array;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class PlayerRepository {

    private static Player map(ResultSet rs) throws SQLException {
        return new Player(
                rs.getString("tag"),
                rs.getString("name"),
                rs.getInt("trophies"),
                rs.getInt("highest_trophies"),
                rs.getInt("exp_level"),
                rs.getInt("icon_id"),
                rs.getString("club_name"),
                rs.getObject("updated_at", LocalDateTime.class),
                rs.getObject("last_battle_check", LocalDateTime.class),
                rs.getObject("last_visit", LocalDateTime.class)
        );
    }

    public Optional<Player> findByTag(String tag) {
        String sql = "SELECT * FROM players WHERE tag = ?";
        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tag);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw Database.error(e);
        }
    }

    public List<Player> findByTags(List<String> tags) {
        if (tags.isEmpty()) return List.of();
        String sql = "SELECT p.* FROM players p WHERE p.tag = ANY(?)";
        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            Array arr = con.createArrayOf("text", tags.toArray());
            ps.setArray(1, arr);
            Map<String, Player> found = new HashMap<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Player p = map(rs);
                    found.put(p.getTag(), p);
                }
            }
            return tags.stream().map(found::get).filter(Objects::nonNull).toList();
        } catch (SQLException e) {
            throw Database.error(e);
        }
    }

    public void insertPlayer(Player p) {
        String sql = "INSERT INTO players (tag, name, trophies, highest_trophies, exp_level, icon_id, club_name, updated_at) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, NOW()) "
                + "ON CONFLICT (tag) DO UPDATE SET name = EXCLUDED.name, trophies = EXCLUDED.trophies, "
                + "highest_trophies = EXCLUDED.highest_trophies, exp_level = EXCLUDED.exp_level, "
                + "icon_id = EXCLUDED.icon_id, club_name = EXCLUDED.club_name, updated_at = NOW()";
        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getTag());
            ps.setString(2, p.getName());
            ps.setInt(3, p.getTrophies());
            ps.setInt(4, p.getHighestTrophies());
            ps.setInt(5, p.getExpLevel());
            ps.setInt(6, p.getIconId());
            ps.setString(7, p.getClubName());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw Database.error(e);
        }
    }

    public void updateLastVisit(String tag) {
        update("UPDATE players SET last_visit = NOW() WHERE tag = ?", tag);
    }

    public void markBattleCheck(String tag) {
        update("UPDATE players SET last_battle_check = NOW() WHERE tag = ?", tag);
    }

    private void update(String sql, String tag) {
        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tag);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw Database.error(e);
        }
    }
}