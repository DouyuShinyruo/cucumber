Feature: Kafka Agent Demo

  Demonstrates Kafka messaging operations through the KafkaAgent.

  Scenario: Send and receive a message
    Then MyKafkaAgentOut sends message "hello from cucumber"
    Then MyKafkaAgentIn should receive a message containing "hello from cucumber"

  Scenario: Send batch messages
    Then MyKafkaAgentOut sends messages
      | message              |
      | first message        |
      | second message       |
      | third message        |
    Then MyKafkaAgentIn receives a message
    Then MyKafkaAgentIn receives a message
    Then MyKafkaAgentIn receives a message
