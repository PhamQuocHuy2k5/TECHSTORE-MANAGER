TECHSTORE SQL INIT HOTFIX - 2026-11-23

Why: Original INITIALIZE_DEMO_DB.ps1 used an unreliable constructor invocation and silently ignored connection errors, returning a misleading SQL-not-running message. This patch uses SqlConnection::new, reports the real error, and defaults explicitly to localhost\SQLEXPRESS.

Prerequisite: Run first-time setup ONLY on a machine where localhost\SQLEXPRESS connects, database TechStoreManagerDemo does not exist, and you intend to create a NEW demo database. Stop other TechStore windows.

1. Extract ZIP to new folder. Do not copy over existing config, logs, or database.
2. Run INITIALIZE_DEMO_DB.bat.
3. Verify Server: localhost\SQLEXPRESS and type TAO DEMO to consent to a NEW database and DEMO seed.
4. If any SQL script fails, STOP. Do not rerun initializer, and do not delete the partially created database. Report exact SQL failed script and batch.
5. Only after 11/11 tables pass, run START_TECHSTORE.bat.

No SQL Server instance is stopped/restarted by the script. No existing database is dropped. Initialization has not been tested against user's actual Windows SQL Server; success is contingent on the local execution and schema compatibility.
