TECHSTORE MANAGER V4.1.3 - SQL RECOVERY HOTFIX

Issue: 05-products-upgrade.sql referenced BaoHanhThang within same SQL batch where it was added. SQL Server compiles the batch before the ALTER TABLE runs; Invalid column name BaoHanhThang.

Already ran 01, 02, 03, 04 and failed 05?
1. Close the app and backup TechStoreManagerDemo if it contains valuable data.
2. Run RESUME_PARTIAL_DEMO_DB.bat from the project root.
3. Verify server localhost\SQLEXPRESS; type TIEP TUC.
4. Wait for all four scripts to PASS and schema verified 11/11.
5. Run START_TECHSTORE.bat.

DO NOT rerun INITIALIZE_DEMO_DB.bat; it refuses when database exists.
DO NOT DROP or reset TechStoreManagerDemo.

For NEW installations use INITIALIZE_DEMO_DB.bat in this repaired package instead.

QA: SQL migration fix and recovery flow were reviewed statically. Cannot run SQL Server Windows in this environment; obtain PASS log on target system.
