package com.bus.service;

import com.bus.db.DatabaseManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * BusService
 * Pure-Java equivalent of the Spring BusService.java.
 *
 * ALL original logic preserved:
 *   login(user, pass)          → returns true / false (no exception here for console UX)
 *   addBus(num, src, dest)     → INSERT into SQLite buses table
 *   showAllBuses()             → SELECT * from buses, print table
 *   trackBus(id)               → SELECT by id, print tracking info
 *   deleteBus(id)              → DELETE by id
 */
public class BusService {

    // Original hardcoded credentials (unchanged from Spring version)
    private static final String ADMIN    = "admin";
    private static final String PASSWORD = "1234";

    private static final String RESET  = "\u001B[0m";
    private static final String BOLD   = "\u001B[1m";
    private static final String GREEN  = "\u001B[32m";
    private static final String RED    = "\u001B[31m";
    private static final String CYAN   = "\u001B[36m";
    private static final String YELLOW = "\u001B[33m";

    // ── login ────────────────────────────────────────────────────────────────
    public boolean login(String user, String pass) {
        return ADMIN.equals(user) && PASSWORD.equals(pass);
    }

    // ── addBus ───────────────────────────────────────────────────────────────
    public String addBus(String number, String source, String destination) {
        String checkSql  = "SELECT COUNT(*) FROM buses WHERE number = ?";
        String insertSql = "INSERT INTO buses (number, source, destination, status) VALUES (?, ?, ?, 'Running')";

        try (Connection conn = DatabaseManager.getConnection()) {
            // Duplicate check (matches DuplicateBusException in Spring version)
            try (PreparedStatement check = conn.prepareStatement(checkSql)) {
                check.setString(1, number);
                ResultSet rs = check.executeQuery();
                if (rs.next() && rs.getInt(1) > 0) {
                    return RED + "✘  Bus with number '" + number + "' already exists!" + RESET;
                }
            }

            // Insert
            try (PreparedStatement insert = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                insert.setString(1, number);
                insert.setString(2, source);
                insert.setString(3, destination);
                insert.executeUpdate();

                ResultSet keys = insert.getGeneratedKeys();
                long newId = keys.next() ? keys.getLong(1) : -1;

                return GREEN + "✔  Bus added successfully! (ID: " + newId + ")" + RESET;
            }

        } catch (SQLException e) {
            return RED + "✘  Database error: " + e.getMessage() + RESET;
        }
    }

    // ── showAllBuses ─────────────────────────────────────────────────────────
    public void showAllBuses() {
        String sql = "SELECT id, number, source, destination, status FROM buses ORDER BY id";

        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt  = conn.createStatement();
             ResultSet rs    = stmt.executeQuery(sql)) {

            List<String[]> rows = new ArrayList<>();
            while (rs.next()) {
                rows.add(new String[]{
                        String.valueOf(rs.getLong("id")),
                        rs.getString("number"),
                        rs.getString("source"),
                        rs.getString("destination"),
                        rs.getString("status") + " \uD83D\uDE8D"
                });
            }

            if (rows.isEmpty()) {
                System.out.println(YELLOW + "  No buses available." + RESET);
                return;
            }

            // Print formatted table
            printTable(
                new String[]{"ID", "Bus Number", "Source", "Destination", "Status"},
                rows
            );

        } catch (SQLException e) {
            System.out.println(RED + "✘  Database error: " + e.getMessage() + RESET);
        }
    }

    // ── trackBus ─────────────────────────────────────────────────────────────
    public void trackBus(long id) {
        String sql = "SELECT id, number, source, destination, status FROM buses WHERE id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();

            if (!rs.next()) {
                // Matches BusNotFoundException from Spring version
                System.out.println(RED + "✘  Bus not found with ID: " + id + RESET);
                return;
            }

            String number      = rs.getString("number");
            String source      = rs.getString("source");
            String destination = rs.getString("destination");
            String status      = rs.getString("status");

            System.out.println(CYAN + BOLD);
            System.out.println("  ┌─────────────────────────────────────────┐");
            System.out.printf ("  │  Tracking Bus: %-26s│%n", number);
            System.out.println("  ├─────────────────────────────────────────┤");
            System.out.printf ("  │  ID          : %-26s│%n", id);
            System.out.printf ("  │  Route       : %-26s│%n", source + " → " + destination);
            System.out.printf ("  │  Status      : %-26s│%n", status + " 🚍");
            System.out.println("  └─────────────────────────────────────────┘");
            System.out.print(RESET);

        } catch (SQLException e) {
            System.out.println(RED + "✘  Database error: " + e.getMessage() + RESET);
        }
    }

    // ── deleteBus ────────────────────────────────────────────────────────────
    public void deleteBus(long id) {
        String checkSql  = "SELECT number FROM buses WHERE id = ?";
        String deleteSql = "DELETE FROM buses WHERE id = ?";

        try (Connection conn = DatabaseManager.getConnection()) {
            // Existence check (matches BusNotFoundException from Spring version)
            String busNumber = null;
            try (PreparedStatement check = conn.prepareStatement(checkSql)) {
                check.setLong(1, id);
                ResultSet rs = check.executeQuery();
                if (rs.next()) {
                    busNumber = rs.getString("number");
                }
            }

            if (busNumber == null) {
                System.out.println(RED + "✘  Bus not found with ID: " + id + RESET);
                return;
            }

            try (PreparedStatement del = conn.prepareStatement(deleteSql)) {
                del.setLong(1, id);
                del.executeUpdate();
                System.out.println(GREEN + "✔  Bus '" + busNumber + "' (ID: " + id + ") removed successfully." + RESET);
            }

        } catch (SQLException e) {
            System.out.println(RED + "✘  Database error: " + e.getMessage() + RESET);
        }
    }

    // ── Utility: print a formatted ASCII table ───────────────────────────────
    private void printTable(String[] headers, List<String[]> rows) {
        int cols = headers.length;
        int[] widths = new int[cols];

        // Compute column widths
        for (int i = 0; i < cols; i++) {
            widths[i] = headers[i].length();
        }
        for (String[] row : rows) {
            for (int i = 0; i < cols; i++) {
                widths[i] = Math.max(widths[i], row[i].length());
            }
        }

        String separator = buildSeparator(widths);
        System.out.println(separator);
        System.out.print(BOLD + CYAN + "|");
        for (int i = 0; i < cols; i++) {
            System.out.printf(" %-" + widths[i] + "s |", headers[i]);
        }
        System.out.println(RESET);
        System.out.println(separator);

        for (String[] row : rows) {
            System.out.print("|");
            for (int i = 0; i < cols; i++) {
                System.out.printf(" %-" + widths[i] + "s |", row[i]);
            }
            System.out.println();
        }
        System.out.println(separator);
        System.out.println("  Total: " + rows.size() + " bus(es)");
    }

    private String buildSeparator(int[] widths) {
        StringBuilder sb = new StringBuilder("+");
        for (int w : widths) {
            sb.append("-".repeat(w + 2)).append("+");
        }
        return sb.toString();
    }
}
