# Bus Tracking System — Console Application

A standalone console (terminal) version of the **BusTrackingSystem** Spring Boot project,
backed by the same `busdb.sqlite` database file.

---

## Requirements

| Requirement | Version |
|-------------|---------|
| Python      | 3.8+    |
| sqlite3     | built-in (no install needed) |

No pip installs, no Spring, no Maven. Just Python.

---

## How to Run

```bash
python3 bus_tracking.py
```

---

## Login Credentials

| Field    | Value   |
|----------|---------|
| Username | `admin` |
| Password | `1234`  |

---

## Features (Menu)

| Option | Action        | Description                              |
|--------|---------------|------------------------------------------|
| 1      | Add Bus       | Add a new bus with number, source, dest  |
| 2      | View All Buses| Show all buses in a formatted table      |
| 3      | Track Bus     | Track a bus by its ID                    |
| 4      | Delete Bus    | Delete a bus by ID (with confirmation)   |
| 5      | Exit          | Quit the application                     |

---

## Database

- File: `busdb.sqlite` (created automatically in the current directory)
- Schema matches the Spring Boot JPA entity exactly:

```sql
CREATE TABLE buses (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    number      TEXT NOT NULL UNIQUE,
    source      TEXT NOT NULL,
    destination TEXT NOT NULL,
    status      TEXT NOT NULL DEFAULT 'Running'
);
```

> If you already have a `busdb.sqlite` from the Spring Boot app, just place it in
> the same folder — this console app will read and write the exact same data.

---

## Java Source Files

The `java/` folder contains the ready-to-compile standalone Java console app.
To compile and run it (requires Java 17+ and `sqlite-jdbc-3.45.1.0.jar` in `lib/`):

```bash
# Download the JDBC driver
# https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.45.1.0/sqlite-jdbc-3.45.1.0.jar

# Compile
javac -cp lib/sqlite-jdbc-3.45.1.0.jar -d out $(find java/src -name "*.java")

# Run
java -cp "out:lib/sqlite-jdbc-3.45.1.0.jar" com.bus.Main
```

---

## Differences from Spring Boot version

| Feature           | Spring Boot          | Console App              |
|-------------------|----------------------|--------------------------|
| Interface         | Web UI + REST API    | Terminal / stdin-stdout  |
| DB access         | JPA / Hibernate      | Direct JDBC / sqlite3    |
| Auth              | HTTP session         | In-memory login check    |
| Same DB file      | ✅ busdb.sqlite       | ✅ busdb.sqlite           |
| Same credentials  | ✅ admin / 1234       | ✅ admin / 1234           |
| Same schema       | ✅                    | ✅                        |
