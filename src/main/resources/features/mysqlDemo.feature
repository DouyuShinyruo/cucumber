Feature: MySQL Agent Demo

  Demonstrates MySQL database operations through the MySqlAgent.

  Scenario: Query data from database
    Given MyMySqlAgent has connected to the database
    Then MyMySqlAgent executes query "SELECT 1"
    Then MyMySqlAgent query should return 1 rows
    Then MyMySqlAgent disconnect from the database

  Scenario: Execute update and verify
    Given MyMySqlAgent has connected to the database
    Then MyMySqlAgent executes update "CREATE TABLE IF NOT EXISTS test_table (id INT PRIMARY KEY, name VARCHAR(100))"
    Then MyMySqlAgent executes update "INSERT INTO test_table (id, name) VALUES (1, 'hello')"
    Then MyMySqlAgent executes query "SELECT name FROM test_table WHERE id = 1"
    Then MyMySqlAgent query result column "name" should contain "hello"
    Then MyMySqlAgent executes update "DROP TABLE IF EXISTS test_table"
    Then MyMySqlAgent disconnect from the database
