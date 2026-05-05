package com.bus;

import com.bus.db.DatabaseManager;
import com.bus.service.BusService;

import java.util.Scanner;

/**
 * Bus Tracking System - Console Application
 * Standalone Java app with SQLite backend (no Spring required)
 *
 * Credentials: admin / 1234
 */
public class Main {

    private static final String RESET  = "\u001B[0m";
    private static final String BOLD   = "\u001B[1m";
    private static final String CYAN   = "\u001B[36m";
    private static final String GREEN  = "\u001B[32m";
    private static final String RED    = "\u001B[31m";
    private static final String YELLOW = "\u001B[33m";
    private static final String BLUE   = "\u001B[34m";

    public static void main(String[] args) {
        // Initialize DB (creates busdb.sqlite + buses table if not present)
        DatabaseManager.initialize();

        BusService service = new BusService();
        Scanner scanner = new Scanner(System.in);

        printBanner();

        // ── Login ────────────────────────────────────────────────────────────
        boolean loggedIn = false;
        while (!loggedIn) {
            System.out.print(BOLD + "Username: " + RESET);
            String user = scanner.nextLine().trim();
            System.out.print(BOLD + "Password: " + RESET);
            String pass = scanner.nextLine().trim();

            if (service.login(user, pass)) {
                System.out.println(GREEN + "\n✔  Login successful! Welcome, Admin." + RESET);
                loggedIn = true;
            } else {
                System.out.println(RED + "✘  Invalid username or password. Try again.\n" + RESET);
            }
        }

        // ── Main Menu Loop ───────────────────────────────────────────────────
        boolean running = true;
        while (running) {
            printMenu();
            System.out.print(BOLD + "Enter your choice: " + RESET);
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> addBus(scanner, service);
                case "2" -> showAllBuses(service);
                case "3" -> trackBus(scanner, service);
                case "4" -> deleteBus(scanner, service);
                case "5" -> {
                    System.out.println(CYAN + "\n👋  Goodbye! Thank you for using Bus Tracking System." + RESET);
                    running = false;
                }
                default  -> System.out.println(RED + "✘  Invalid choice. Please enter 1-5.\n" + RESET);
            }
        }

        scanner.close();
        DatabaseManager.close();
    }

    // ── UI Helpers ──────────────────────────────────────────────────────────

    private static void printBanner() {
        System.out.println(CYAN + BOLD);
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║       🚌  BUS TRACKING SYSTEM  🚌        ║");
        System.out.println("║          Console Application             ║");
        System.out.println("╚══════════════════════════════════════════╝");
        System.out.println(RESET);
    }

    private static void printMenu() {
        System.out.println(BLUE + BOLD + "\n════════════════ MENU ════════════════" + RESET);
        System.out.println("  1. ➕  Add Bus");
        System.out.println("  2. 📋  View All Buses");
        System.out.println("  3. 🔍  Track Bus");
        System.out.println("  4. 🗑️   Delete Bus");
        System.out.println("  5. 🚪  Exit");
        System.out.println(BLUE + "══════════════════════════════════════" + RESET);
    }

    // ── Case 1: Add Bus ─────────────────────────────────────────────────────
    private static void addBus(Scanner scanner, BusService service) {
        System.out.println(YELLOW + "\n── Add New Bus ──" + RESET);
        System.out.print("Bus Number  : ");
        String number = scanner.nextLine().trim();
        System.out.print("Source      : ");
        String source = scanner.nextLine().trim();
        System.out.print("Destination : ");
        String destination = scanner.nextLine().trim();

        if (number.isEmpty() || source.isEmpty() || destination.isEmpty()) {
            System.out.println(RED + "✘  All fields are required." + RESET);
            return;
        }

        String result = service.addBus(number, source, destination);
        System.out.println(result);
    }

    // ── Case 2: View All Buses ──────────────────────────────────────────────
    private static void showAllBuses(BusService service) {
        System.out.println(YELLOW + "\n── All Buses ──" + RESET);
        service.showAllBuses();
    }

    // ── Case 3: Track Bus ───────────────────────────────────────────────────
    private static void trackBus(Scanner scanner, BusService service) {
        System.out.println(YELLOW + "\n── Track Bus ──" + RESET);
        System.out.print("Enter Bus ID: ");
        String input = scanner.nextLine().trim();
        try {
            long id = Long.parseLong(input);
            service.trackBus(id);
        } catch (NumberFormatException e) {
            System.out.println(RED + "✘  Invalid ID. Please enter a number." + RESET);
        }
    }

    // ── Case 4: Delete Bus ──────────────────────────────────────────────────
    private static void deleteBus(Scanner scanner, BusService service) {
        System.out.println(YELLOW + "\n── Delete Bus ──" + RESET);
        System.out.print("Enter Bus ID to delete: ");
        String input = scanner.nextLine().trim();
        try {
            long id = Long.parseLong(input);
            System.out.print(RED + "⚠  Are you sure? (yes/no): " + RESET);
            String confirm = scanner.nextLine().trim();
            if (confirm.equalsIgnoreCase("yes") || confirm.equalsIgnoreCase("y")) {
                service.deleteBus(id);
            } else {
                System.out.println("Deletion cancelled.");
            }
        } catch (NumberFormatException e) {
            System.out.println(RED + "✘  Invalid ID. Please enter a number." + RESET);
        }
    }
}
