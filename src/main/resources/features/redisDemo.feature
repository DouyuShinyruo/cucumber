Feature: Redis Agent Demo

  Demonstrates Redis operations: String CRUD, TTL, Hash operations.

  Scenario: String set and get
    Given MyRedisAgent has connected to Redis
    When MyRedisAgent sets key "test:hello" to value "world"
    Then MyRedisAgent key "test:hello" should have value "world"
    Then MyRedisAgent key "test:hello" should exist
    When MyRedisAgent deletes key "test:hello"
    Then MyRedisAgent key "test:hello" should not exist

  Scenario: Key with TTL
    Given MyRedisAgent has connected to Redis
    When MyRedisAgent sets key "test:temp" to value "expires" with TTL of 60 seconds
    Then MyRedisAgent key "test:temp" should have value "expires"
    Then MyRedisAgent key "test:temp" should have TTL greater than 0

  Scenario: Hash operations
    Given MyRedisAgent has connected to Redis
    When MyRedisAgent sets hash "test:user:1001" with field "name" to "John"
    When MyRedisAgent sets hash "test:user:1001" with field "email" to "john@example.com"
    Then MyRedisAgent hash "test:user:1001" field "name" should be "John"
    Then MyRedisAgent hash "test:user:1001" field "email" should be "john@example.com"
    When MyRedisAgent deletes hash "test:user:1001" field "email"
    Then MyRedisAgent hash "test:user:1001" field "name" should be "John"
