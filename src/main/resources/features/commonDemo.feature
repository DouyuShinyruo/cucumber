Feature: Common Utility Steps

  Demonstrates common utility operations: variables, wait, JSON assertions, file operations.

  Scenario: Store and reference variables
    When I store "user-123" as variable "userId"
    When I store "Hello @userId" as variable "greeting"
    When I generate random uuid and store as variable "requestId"
    When I generate random email and store as variable "userEmail"

  Scenario: Wait operation
    When I wait 1 seconds

  Scenario: JSON path assertions
    Given json string is:
      """
      {"name": "John", "age": 30, "address": {"city": "New York"}}
      """
    Then JSON path "$.name" should be "John"
    And JSON path "$.age" should be 30
    And JSON path "$.age" should be greater than 25
    And JSON path "$.address.city" should be "New York"
    And JSON path "$.address" should exist

  Scenario: Store JSON path as variable
    Given json string is:
      """
      {"user": {"id": "abc-123", "role": "admin"}}
      """
    When I store response JSON path "$.user.id" as variable "uid"
    When I store response JSON path "$.user.role" as variable "role"

  Scenario: File operations
    When I create file "test-output.json" with content:
      """
      {"status": "success", "count": 1}
      """
    Then file "test-output.json" should exist
    And file "test-output.json" should contain text "success"
