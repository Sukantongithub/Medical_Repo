# Setup Guide

## Prerequisites

1. Install Java 25.
2. Install Maven 3.9+.
3. Install MySQL only if you want LAN multi-system mode.
4. Install VS Code with Java and JavaFX support.

## SQLite single-system mode

1. Keep `db.mode=sqlite` in `src/main/resources/application.properties`.
2. Run the application.
3. The database file is created under `database/hospital.db`.

## MySQL LAN mode

1. Install MySQL on one LAN machine.
2. Create a database named `hospital_hrms`.
3. Create a user such as `hrms_app` with a strong password.
4. Set `db.mode=mysql` in `src/main/resources/application.properties`.
5. Set the server IP in `db.mysql.host`.
6. Run the app on each client PC; all clients will use the same LAN database.

## First run

1. Start the app.
2. Let the schema and seed data initialize.
3. Log in with `admin / admin123`.
4. Change the default password immediately.

## Packaging on Windows

1. Build a runtime image with `jpackage`.
2. Ship the packaged app with the Java runtime.
3. Keep the MySQL host powered and reachable on the LAN.
