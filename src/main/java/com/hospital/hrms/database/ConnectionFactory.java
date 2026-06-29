package com.hospital.hrms.database;

import com.hospital.hrms.config.AppConfig;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConnectionFactory {
    private static final String SQLITE_PREFIX = "jdbc:sqlite:";
    private static final String MYSQL_PREFIX = "jdbc:mysql://";

    private ConnectionFactory() {
    }

    public static Connection getConnection() throws SQLException {
        String mode = AppConfig.get("db.mode", "sqlite").trim().toLowerCase();
        return switch (mode) {
            case "mysql" -> getMySqlConnection();
            default -> getSqliteConnection();
        };
    }

    private static Connection getSqliteConnection() throws SQLException {
        String relativePath = AppConfig.get("db.sqlite.path", "database/hospital.db");
        Path databasePath = Paths.get(relativePath).toAbsolutePath();
        try {
            Files.createDirectories(databasePath.getParent());
        } catch (Exception exception) {
            throw new SQLException("Unable to create SQLite database directory", exception);
        }
        return DriverManager.getConnection(SQLITE_PREFIX + databasePath);
    }

    private static Connection getMySqlConnection() throws SQLException {
        String host = AppConfig.get("db.mysql.host", "127.0.0.1");
        String port = AppConfig.get("db.mysql.port", "3306");
        String database = AppConfig.get("db.mysql.database", "hospital_hrms");
        String username = AppConfig.get("db.mysql.username", "root");
        String password = AppConfig.get("db.mysql.password", "");
        String url = MYSQL_PREFIX + host + ":" + port + "/" + database +
                "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&createDatabaseIfNotExist=true";
        return DriverManager.getConnection(url, username, password);
    }
}
