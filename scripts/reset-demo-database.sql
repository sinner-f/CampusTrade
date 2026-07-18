-- DANGER / 危险命令：仅用于答辩演示环境重置。
-- This drops and recreates the local demo database. Do not run against real data.
DROP DATABASE IF EXISTS campus_secondhand;
SOURCE sql/01_create_database.sql;
SOURCE sql/02_create_tables.sql;
SOURCE sql/03_insert_mock_data.sql;
SOURCE sql/04_update_indexes.sql;
