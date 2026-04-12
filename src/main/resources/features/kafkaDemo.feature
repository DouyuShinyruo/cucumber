Feature: Kafka Agent Demo

  Demonstrates Kafka messaging operations: send, receive, batch, JSON validation.

  Scenario: Send and receive a message
    Given MyKafkaAgentIn has subscribed to topic "test.in"
    Then MyKafkaAgentOut sends message "hello from cucumber"
    Then MyKafkaAgentIn waits for message
    Then MyKafkaAgentIn should receive a message containing "hello from cucumber"

  Scenario: Send batch messages
    Given MyKafkaAgentIn has subscribed to topic "test.in"
    Then MyKafkaAgentOut sends messages
      | message              |
      | first message        |
      | second message       |
      | third message        |
    Then MyKafkaAgentIn should receive at least 3 messages

  Scenario: Send and validate JSON message
    Given MyKafkaAgentIn has subscribed to topic "test.in"
    Then MyKafkaAgentOut sends message "{\"userId\":\"123\",\"action\":\"login\",\"timestamp\":1700000000}"
    Then MyKafkaAgentIn waits for message
    Then MyKafkaAgentIn received message should be valid JSON
    Then MyKafkaAgentIn received message JSON path "$.userId" should be "123"
    Then MyKafkaAgentIn received message JSON path "$.action" should be "login"
