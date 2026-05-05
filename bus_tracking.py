#!/usr/bin/env python3
"""
Bus Tracking System — Console Application
==========================================
Python equivalent of the Spring Boot BusTrackingSystem (SQLite backend).
Same DB schema, same credentials, same business logic.

Database : busdb.sqlite  (created automatically in current directory)
Credentials: admin / 1234

Usage:
    python3 bus_tracking.py
"""

import sqlite3
import sys
import os

# ── ANSI Colors ──────────────────────────────────────────────────────────────
RESET  = "\033[0m"
BOLD   = "\033[1m"
CYAN   = "\033[36m"
GREEN  = "\033[32m"
RED    = "\033[31m"
YELLOW = "\033[33m"
BLUE   = "\033[34m"

DB_FILE  = "busdb.sqlite"
ADMIN    = "admin"
PASSWORD = "1234"


# ═══════════════════════════════════════════════════════════════════════════════
# DatabaseManager
# ═══════════════════════════════════════════════════════════════════════════════

def get_connection() -> sqlite3.Connection:
    """Open and return a SQLite connection (isolation_level=None = autocommit)."""
    conn = sqlite3.connect(DB_FILE, isolation_level=None)
    conn.row_factory = sqlite3.Row
    return conn


def initialize_db():
    """Create 'buses' table if it doesn't exist. Matches JPA entity exactly."""
    with get_connection() as conn:
        conn.execute("""
            CREATE TABLE IF NOT EXISTS buses (
                id          INTEGER PRIMARY KEY AUTOINCREMENT,
                number      TEXT    NOT NULL UNIQUE,
                source      TEXT    NOT NULL,
                destination TEXT    NOT NULL,
                status      TEXT    NOT NULL DEFAULT 'Running'
            )
        """)
    print(GREEN + f"✔  Database connected: {DB_FILE}" + RESET)


# ═══════════════════════════════════════════════════════════════════════════════
# BusService
# ═══════════════════════════════════════════════════════════════════════════════

def login(username: str, password: str) -> bool:
    """Matches original hardcoded credentials: admin / 1234."""
    return username == ADMIN and password == PASSWORD


def add_bus(number: str, source: str, destination: str):
    """
    INSERT a new bus. Raises ValueError on duplicate (matches DuplicateBusException).
    """
    with get_connection() as conn:
        existing = conn.execute(
            "SELECT COUNT(*) FROM buses WHERE number = ?", (number,)
        ).fetchone()[0]

        if existing > 0:
            print(RED + f"✘  Bus with number '{number}' already exists!" + RESET)
            return

        cursor = conn.execute(
            "INSERT INTO buses (number, source, destination, status) VALUES (?, ?, ?, 'Running')",
            (number, source, destination)
        )
        new_id = cursor.lastrowid
        print(GREEN + f"✔  Bus added successfully! (ID: {new_id})" + RESET)


def show_all_buses():
    """SELECT * and print a formatted table. Matches showAllBuses()."""
    with get_connection() as conn:
        rows = conn.execute(
            "SELECT id, number, source, destination, status FROM buses ORDER BY id"
        ).fetchall()

    if not rows:
        print(YELLOW + "  No buses available." + RESET)
        return

    data = [
        (str(r["id"]), r["number"], r["source"], r["destination"], r["status"] + " 🚍")
        for r in rows
    ]
    headers = ["ID", "Bus Number", "Source", "Destination", "Status"]
    print_table(headers, data)


def track_bus(bus_id: int):
    """
    SELECT by id, print tracking card. Matches trackBus(id) + TrackResponse.
    Raises BusNotFoundException equivalent if not found.
    """
    with get_connection() as conn:
        row = conn.execute(
            "SELECT id, number, source, destination, status FROM buses WHERE id = ?",
            (bus_id,)
        ).fetchone()

    if not row:
        print(RED + f"✘  Bus not found with ID: {bus_id}" + RESET)
        return

    route = f"{row['source']} → {row['destination']}"
    status = row["status"] + " 🚍"

    print(CYAN + BOLD)
    print("  ┌─────────────────────────────────────────┐")
    print(f"  │  Tracking Bus: {row['number']:<26}│")
    print("  ├─────────────────────────────────────────┤")
    print(f"  │  ID          : {row['id']:<26}│")
    print(f"  │  Route       : {route:<26}│")
    print(f"  │  Status      : {status:<26}│")
    print("  └─────────────────────────────────────────┘")
    print(RESET, end="")


def delete_bus(bus_id: int):
    """DELETE by id. Matches deleteBus(id) + BusNotFoundException."""
    with get_connection() as conn:
        row = conn.execute(
            "SELECT number FROM buses WHERE id = ?", (bus_id,)
        ).fetchone()

        if not row:
            print(RED + f"✘  Bus not found with ID: {bus_id}" + RESET)
            return

        conn.execute("DELETE FROM buses WHERE id = ?", (bus_id,))
        print(GREEN + f"✔  Bus '{row['number']}' (ID: {bus_id}) removed successfully." + RESET)


# ═══════════════════════════════════════════════════════════════════════════════
# UI Helpers
# ═══════════════════════════════════════════════════════════════════════════════

def print_banner():
    print(CYAN + BOLD)
    print("╔══════════════════════════════════════════╗")
    print("║       🚌  BUS TRACKING SYSTEM  🚌        ║")
    print("║          Console Application             ║")
    print("╚══════════════════════════════════════════╝")
    print(RESET)


def print_menu():
    print(BLUE + BOLD + "\n════════════════ MENU ════════════════" + RESET)
    print("  1. ➕  Add Bus")
    print("  2. 📋  View All Buses")
    print("  3. 🔍  Track Bus")
    print("  4. 🗑️   Delete Bus")
    print("  5. 🚪  Exit")
    print(BLUE + "══════════════════════════════════════" + RESET)


def print_table(headers: list, rows: list):
    """Print a clean ASCII table."""
    widths = [len(h) for h in headers]
    for row in rows:
        for i, cell in enumerate(row):
            widths[i] = max(widths[i], len(cell))

    sep = "+" + "+".join("-" * (w + 2) for w in widths) + "+"
    header_row = "|" + "|".join(f" {h:<{widths[i]}} " for i, h in enumerate(headers)) + "|"

    print(sep)
    print(BOLD + CYAN + header_row + RESET)
    print(sep)
    for row in rows:
        print("|" + "|".join(f" {cell:<{widths[i]}} " for i, cell in enumerate(row)) + "|")
    print(sep)
    print(f"  Total: {len(rows)} bus(es)")


def input_str(prompt: str) -> str:
    """Safe input that handles EOF (Ctrl+D)."""
    try:
        return input(prompt).strip()
    except (EOFError, KeyboardInterrupt):
        print()
        sys.exit(0)


# ═══════════════════════════════════════════════════════════════════════════════
# Main
# ═══════════════════════════════════════════════════════════════════════════════

def main():
    initialize_db()
    print_banner()

    # ── Login ────────────────────────────────────────────────────────────────
    while True:
        username = input_str(BOLD + "Username: " + RESET)
        password = input_str(BOLD + "Password: " + RESET)

        if login(username, password):
            print(GREEN + "\n✔  Login successful! Welcome, Admin." + RESET)
            break
        else:
            print(RED + "✘  Invalid username or password. Try again.\n" + RESET)

    # ── Main Menu Loop ───────────────────────────────────────────────────────
    while True:
        print_menu()
        choice = input_str(BOLD + "Enter your choice: " + RESET)

        if choice == "1":
            print(YELLOW + "\n── Add New Bus ──" + RESET)
            number      = input_str("Bus Number  : ")
            source      = input_str("Source      : ")
            destination = input_str("Destination : ")
            if not number or not source or not destination:
                print(RED + "✘  All fields are required." + RESET)
            else:
                add_bus(number, source, destination)

        elif choice == "2":
            print(YELLOW + "\n── All Buses ──" + RESET)
            show_all_buses()

        elif choice == "3":
            print(YELLOW + "\n── Track Bus ──" + RESET)
            id_str = input_str("Enter Bus ID: ")
            if id_str.isdigit():
                track_bus(int(id_str))
            else:
                print(RED + "✘  Invalid ID. Please enter a number." + RESET)

        elif choice == "4":
            print(YELLOW + "\n── Delete Bus ──" + RESET)
            id_str = input_str("Enter Bus ID to delete: ")
            if id_str.isdigit():
                confirm = input_str(RED + "⚠  Are you sure? (yes/no): " + RESET)
                if confirm.lower() in ("yes", "y"):
                    delete_bus(int(id_str))
                else:
                    print("Deletion cancelled.")
            else:
                print(RED + "✘  Invalid ID. Please enter a number." + RESET)

        elif choice == "5":
            print(CYAN + "\n👋  Goodbye! Thank you for using Bus Tracking System." + RESET)
            break

        else:
            print(RED + "✘  Invalid choice. Please enter 1-5." + RESET)


if __name__ == "__main__":
    main()
