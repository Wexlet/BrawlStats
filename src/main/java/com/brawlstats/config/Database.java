package com.brawlstats.config;

import com.brawlstats.exception.AppException;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

public final class Database {
    private static final Logger logger = LogManager.getLogger(Database.class);
    private static HikariDataSource dataSource;

    private Database() {}

    public static synchronized void init() {
        if (dataSource == null) {
            HikariConfig c = new HikariConfig();
            c.setJdbcUrl(AppSettings.get("db.url"));
            c.setDriverClassName("org.postgresql.Driver");
            c.setUsername(AppSettings.get("db.username"));
            c.setPassword(AppSettings.get("db.password"));
            c.setMaximumPoolSize(10);
            c.setConnectionTimeout(5000);
            dataSource = new HikariDataSource(c);
        }
    }

    public static Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    public static synchronized void close() {
        if (dataSource != null) dataSource.close();
    }

    public static AppException error(SQLException e) {
        logger.error("Ошибка базы данных", e);
        return new AppException(503, "DB_ERROR", "База данных сейчас недоступна. Попробуйте позже.", e);
    }

}
