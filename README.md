<<<<<<< HEAD
# Hospital Resource Management System

LAN-ready, low-cost hospital desktop application built with Java 25, JavaFX, JDBC, SQLite, MySQL, and JasperReports.

## What is included

- JavaFX login and dashboard shell
- BCrypt-based authentication and role model
- SQLite single-system mode
- MySQL LAN multi-system mode
- Database bootstrap and schema script
- Modern JavaFX CSS theme
- Ready-to-extend layered architecture

## Project structure

The repository uses standard Maven layout:

- `src/main/java/com/hospital/hrms/controller`
- `src/main/java/com/hospital/hrms/service`
- `src/main/java/com/hospital/hrms/dao`
- `src/main/java/com/hospital/hrms/model`
- `src/main/java/com/hospital/hrms/util`
- `src/main/java/com/hospital/hrms/config`
- `src/main/java/com/hospital/hrms/report`
- `src/main/resources/fxml`
- `src/main/resources/styles`
- `src/main/resources/db`
- `src/main/resources/application.properties`

## Default startup flow

1. App starts and loads the database configuration.
2. Schema is initialized if required.
3. A default admin account is created on first launch.
4. Login opens the dashboard shell.

## Default credentials

- Username: `admin`
- Password: `admin123`

Change these immediately after the first login.

## Build and run

```bash
mvn clean javafx:run
```

## SQLite mode

Use the default `db.mode=sqlite` in `src/main/resources/application.properties`.
The database file is created locally under `database/hospital.db`.

## MySQL LAN mode

Set `db.mode=mysql` and configure:

- `db.mysql.host=192.168.1.10`
- `db.mysql.port=3306`
- `db.mysql.database=hospital_hrms`
- `db.mysql.username=hrms_app`
- `db.mysql.password=change_me`

Run the MySQL server on one LAN machine and point all clients to that IP.

## Packaging on Windows

Recommended delivery options:

1. Build a fat JAR or runtime image with `jpackage`.
2. Bundle the app with the Java 25 runtime.
3. Keep the MySQL server on a single LAN host for multi-user use.

## Cost model

This design keeps annual infra cost low by using:

- Existing hospital LAN hardware
- SQLite for single PC deployments
- One small MySQL host for shared LAN deployments
- No cloud dependency
=======
# Medical_Repo
>>>>>>> c1d4a0f0d92a86ee06872838e5f90c0fe3c8bcf8
