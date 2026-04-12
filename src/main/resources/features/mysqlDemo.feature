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

  Scenario: Transaction rollback
    Given MyMySqlAgent has connected to the database
    Then MyMySqlAgent executes update "CREATE TABLE IF NOT EXISTS txn_test (id INT PRIMARY KEY, val VARCHAR(50))"
    When MyMySqlAgent begins transaction
    Then MyMySqlAgent executes update "INSERT INTO txn_test (id, val) VALUES (1, 'temp')"
    Then MyMySqlAgent query should return 1 rows
    When MyMySqlAgent rolls back transaction
    Then MyMySqlAgent executes query "SELECT COUNT(*) as cnt FROM txn_test"
    Then MyMySqlAgent query result column "cnt" should contain "0"
    Then MyMySqlAgent executes update "DROP TABLE IF EXISTS txn_test"
    Then MyMySqlAgent disconnect from the database

  Scenario: Parameterized query
    Given MyMySqlAgent has connected to the database
    Then MyMySqlAgent executes update "CREATE TABLE IF NOT EXISTS param_test (id INT PRIMARY KEY, name VARCHAR(100))"
    Then MyMySqlAgent executes update "INSERT INTO param_test (id, name) VALUES (1, 'Alice'), (2, 'Bob')"
    Then MyMySqlAgent executes query "SELECT name FROM param_test WHERE id = ?" with parameters "1"
    Then MyMySqlAgent query result column "name" should contain "Alice"
    Then MyMySqlAgent executes update "DROP TABLE IF EXISTS param_test"
    Then MyMySqlAgent disconnect from the database
