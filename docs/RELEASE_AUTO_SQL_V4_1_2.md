# TechStore Manager V4.1.2 — Automatic Windows SQL Server Setup

## Changed code
- `Db.java`: safer URL construction, proper named-instance / explicit TCP port handling, Windows integrated auth by default, no hard-coded `sa` password. Explicit SQL login still possible when already configured.
- `SqlConnectionProbe.java`: **read-only** JDBC probe for full database schema (11 tables, 4 required product columns) and product count.
- `AUTO_SQL_SETUP.ps1`: detects running local SQL instance, port via registry, authenticates using the current Windows account, writes local config without a password, builds the shaded Maven JAR and downloads Microsoft's official matching auth DLL when available; checks JDBC **before** launch.
- `START_TECHSTORE.bat` and `RUN_APP.bat`: one-click entry points.
- `INITIALIZE_DEMO_DB.bat` / `.ps1`: separate opt-in first-run initialization of a **new** DEMO database, requires typed approval and refuses to run if the database already exists.
- `RUN_REPORT_JOB.bat`: corrected JAR name and Java native DLL path to keep scheduled reports runnable with integrated auth.
- `Main.java`: actionable SQL connection errors.
- `SqlAutoConnectSelfTest.java` and `TEST_AUTO_SQL_CONFIG.bat`: deterministic offline tests.

## Verified locally on Linux, 22 Nov 2026
- Java 21 compilation of all main sources: **PASS** (`javac -encoding UTF-8`).
- SQL URL/auth config tests: **8/8 PASS**.
- Existing smoke/self tests: baseline 19, bulk photos, import 14, period report 26, market 37, dashboard/copilot 21, Ollama 27, stock PRO 28, ML lab 12, stock ledger 24: **PASS offline**.
- SQL DEMO seed static integrity checks: **PASS**. This is not a database execution.
- New Windows PowerShell setup and launcher: **NOT EXECUTED HERE** (Linux environment lacks PowerShell/SQL Server/Windows login).
- Maven shaded-JAR build: **NOT EXECUTED HERE** (Maven unavailable in this container).
- Real SQL Server JDBC connection, CRUD, transactions and UI on Windows: **BLOCKED** until local laptop verification.

## Safety
Normal startup does not run `CREATE DATABASE`, `DROP`, `DELETE`, seed or migration scripts. Integrated Windows Auth requires a Windows identity with SQL permissions, a reachable local SQL Server engine, and the matching Microsoft JDBC auth DLL. Database init is separate and explicit. Do not use this preview as proof of successful Windows integration.
