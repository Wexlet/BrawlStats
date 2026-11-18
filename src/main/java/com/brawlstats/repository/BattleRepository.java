package com.brawlstats.repository;

import com.brawlstats.config.Database;
import com.brawlstats.model.BattleFilter;
import com.brawlstats.model.PlayerBattle;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class BattleRepository {

    public void saveAll(String tag, List<PlayerBattle> list) {
        if (list.isEmpty()) return;

        String sql = "INSERT INTO player_battles (player_tag, battle_time, battle_type, mode, map_name, result, place, "
                + "trophy_change, duration, brawler_id, brawler_name, star_player) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) ON CONFLICT (player_tag, battle_time) DO NOTHING";

        try (Connection connection = Database.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            for (PlayerBattle b : list) {
                ps.setString(1, tag);
                ps.setObject(2, b.getBattleTime());
                ps.setString(3, b.getType());
                ps.setString(4, b.getMode());
                ps.setString(5, b.getMap());
                ps.setString(6, b.getResult());
                setInt(ps, 7, b.getPlace());
                setInt(ps, 8, b.getTrophyChange());
                setInt(ps, 9, b.getDuration());
                setInt(ps, 10, b.getBrawlerId());
                ps.setString(11, b.getBrawlerName());
                ps.setBoolean(12, b.isStarPlayer());
                ps.addBatch();
            }

            ps.executeBatch();

        } catch (SQLException e) {
            throw Database.error(e);
        }
    }

    public List<PlayerBattle> find(String tag, BattleFilter f) {
        StringBuilder sql = new StringBuilder("SELECT * FROM player_battles WHERE player_tag = ?");
        boolean types = !f.getBattleTypes().isEmpty();
        boolean modes = !f.getGameModes().isEmpty();
        boolean brawlers = !f.getBrawlerNames().isEmpty();

        if (types) sql.append(" AND battle_type = ANY(?)");
        if (modes) sql.append(" AND mode = ANY(?)");
        if (brawlers) sql.append(" AND brawler_name = ANY(?)");
        if (f.getStartDate() != null) sql.append(" AND battle_time >= ?");
        sql.append(" ORDER BY battle_time DESC LIMIT ?");

        try (Connection connection = Database.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql.toString())) {

            int i = 1;
            ps.setString(i++, tag);
            if (types) ps.setArray(i++, connection.createArrayOf("text", f.getBattleTypes().toArray()));
            if (modes) ps.setArray(i++, connection.createArrayOf("text", f.getGameModes().toArray()));
            if (brawlers) ps.setArray(i++, connection.createArrayOf("text", f.getBrawlerNames().toArray()));
            if (f.getStartDate() != null) ps.setObject(i++, f.getStartDate());
            ps.setInt(i, f.getMaxResults());

            List<PlayerBattle> playerBattles = new ArrayList<>();

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    playerBattles.add(new PlayerBattle(
                            rs.getObject("battle_time", LocalDateTime.class),
                            rs.getString("battle_type"),
                            rs.getString("mode"),
                            rs.getString("map_name"),
                            rs.getString("result"),
                            intOrNull(rs, "place"),
                            intOrNull(rs, "trophy_change"),
                            intOrNull(rs, "duration"),
                            intOrNull(rs, "brawler_id"),
                            rs.getString("brawler_name"),
                            rs.getBoolean("star_player")));
                }
            }
            return playerBattles;

        } catch (SQLException e) {
            throw Database.error(e);
        }
    }

    public Map<String, List<Map<String, Object>>> getFilterOptions(String tag) {
        try (Connection connection = Database.getConnection()) {
            Map<String, List<Map<String, Object>>> res = new LinkedHashMap<>();
            res.put("types", countByColumn(connection, tag, "battle_type"));
            res.put("modes", countByColumn(connection, tag, "mode"));
            res.put("brawlers", countByColumn(connection, tag, "brawler_name"));
            return res;
        } catch (SQLException e) {
            throw Database.error(e);
        }
    }

    private List<Map<String, Object>> countByColumn(Connection connection, String tag, String column) throws SQLException {
        String sql = "SELECT " + column + " AS v, COUNT(*) AS c FROM player_battles WHERE player_tag = ? AND "
                + column + " IS NOT NULL GROUP BY " + column + " ORDER BY c DESC";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, tag);
            List<Map<String, Object>> rows = new ArrayList<>();

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("v", rs.getString("v"));
                    row.put("c", rs.getInt("c"));
                    rows.add(row);
                }
            }

            return rows;
        }
    }

    private static void setInt(PreparedStatement ps, int idx, Integer v) throws SQLException {
        if (v == null) ps.setNull(idx, Types.INTEGER);
        else ps.setInt(idx, v);
    }
    private static Integer intOrNull(ResultSet rs, String col) throws SQLException {
        int v = rs.getInt(col);
        return rs.wasNull() ? null : v;
    }
}