package com.bus.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * DatabaseManager
 * Manages the SQLite connection and schema for the Bus Tracking System.
 * Creates "busdb.sqlite" in the working directory (same file as the Spring Boot app).
 */
public class DatabaseManager {

    private static final String DB_URL = "jdbc:sqlite:busdb.sqlite";
    private static Connection connection;

    /** Call once at startup — loads driver, opens connection, creates table if needed. */
    public static void initialize() {
        try {
            // Load SQLite JDBC driver
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection(DB_URL);
            connection.setAutoCommit(true);
            createTableIfAbsent();
            System.out.println("✔  Database connected: busdb.sqlite");
        } catch (ClassNotFoundException e) {
            System.err.println("ERROR: SQLite JDBC driver not found. Make sure sqlite-jdbc.jar is in lib/");
            System.exit(1);
        } catch (SQLException e) {
            System.err.println("ERROR: Cannot open database — " + e.getMessage());
            System.exit(1);
        }
    }

    /** Returns the active connection (opened once at startup). */
    public static Connection getConnection() {
        return connection;
    }

    /** Closes the connection on exit. */
    public static void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException ignored) {}
    }

    /**
     * Creates the "buses" table if it doesn't exist.
     * Schema matches the JPA entity from the Spring Boot project exactly.
     */
    private static void createTableIfAbsent() throws SQLException {
        String sql = """
                CREATE TABLE IF NOT EXISTS buses (
                    id          INTEGER PRIMARY KEY AUTOINCREMENT,
                    number      TEXT    NOT NULL UNIQUE,
                    source      TEXT    NOT NULL,
                    destination TEXT    NOT NULL,
                    status      TEXT    NOT NULL DEFAULT 'Running'
                );
                """;
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(sql);
        }
    }
}
