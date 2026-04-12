package io.github.shinyruo.hellocucumber.stepdefs;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.github.shinyruo.hellocucumber.agent.KafkaAgent;
import io.github.shinyruo.hellocucumber.agent.MessagingAgent;
import io.github.shinyruo.hellocucumber.stepdefs.common.BaseStepDefinition;
import lombok.extern.log4j.Log4j2;

import java.util.List;

import static org.testng.Assert.*;

@Log4j2
public class KafkaSteps extends BaseStepDefinition {

    private static final ObjectMapper mapper = new ObjectMapper();

    // --- Send ---

    @Then("{word} sends message {string}")
    public void sendMessage(String agentName, String message) {
        MessagingAgent agent = (MessagingAgent) agentManager.getOrCreateAgent(agentName);
        String processedMessage = scenarioContext.processString(message);
        agent.sendMessage(processedMessage);
        log.info("Agent {} sends message: {}", agentName, processedMessage);
    }

    @Then("{word} sends messages")
    public void sendMessages(String agentName, DataTable dataTable) {
        MessagingAgent agent = (MessagingAgent) agentManager.getOrCreateAgent(agentName);
        List<String> messages = dataTable.asList();
        agent.sendMessages(messages);
        log.info("Agent {} sends {} messages", agentName, messages.size());
    }

    // --- Subscribe ---

    @Given("{word} has subscribed to topic {string}")
    public void subscribeToTopic(String agentName, String topic) {
        KafkaAgent agent = (KafkaAgent) agentManager.getOrCreateAgent(agentName);
        agent.subscribe(topic);
        log.info("Agent {} subscribed to topic: {}", agentName, topic);
    }

    // --- Receive ---

    @Then("{word} receives a message")
    public void receiveMessage(String agentName) {
        MessagingAgent agent = (MessagingAgent) agentManager.getOrCreateAgent(agentName);
        String message = agent.receiveMessage();
        scenarioContext.setContext("lastReceivedMessage", message);
        log.info("Agent {} receives message: {}", agentName, message);
    }

    @Then("{word} should receive a message containing {string}")
    public void shouldReceiveMessageContaining(String agentName, String expectedContent) {
        MessagingAgent agent = (MessagingAgent) agentManager.getOrCreateAgent(agentName);
        String processedExpected = scenarioContext.processString(expectedContent);
        String message = agent.receiveMessage();
        assertNotNull(message, "No message received");
        assertTrue(message.contains(processedExpected),
                "Received message does not contain '" + processedExpected + "'. Actual: " + message);
        scenarioContext.setContext("lastReceivedMessage", message);
        log.info("Agent {} received message containing '{}'", agentName, processedExpected);
    }

    @Then("{word} waits for message")
    public void waitForMessage(String agentName) {
        MessagingAgent agent = (MessagingAgent) agentManager.getOrCreateAgent(agentName);
        String message = agent.receiveMessage();
        scenarioContext.setContext("lastReceivedMessage", message);
        log.info("Agent {} waited and received message: {}", agentName, message);
    }

    // --- Batch Receive ---

    @Then("{word} should receive at least {int} messages")
    public void shouldReceiveAtLeastMessages(String agentName, int minCount) {
        MessagingAgent agent = (MessagingAgent) agentManager.getOrCreateAgent(agentName);
        List<String> messages = agent.receiveMessages();
        scenarioContext.setContext("lastReceivedMessages", messages);
        assertTrue(messages.size() >= minCount,
                "Expected at least " + minCount + " messages, but received " + messages.size());
        log.info("Agent {} received {} messages (expected at least {})", agentName, messages.size(), minCount);
    }

    // --- JSON Validation ---

    @Then("{word} received message should be valid JSON")
    public void receivedMessageShouldBeValidJson(String agentName) {
        String message = (String) scenarioContext.getContext("lastReceivedMessage");
        assertNotNull(message, "No message received");
        try {
            mapper.readTree(message);
            scenarioContext.setContext("lastReceivedJson", message);
            log.info("Agent {} received message is valid JSON", agentName);
        } catch (Exception e) {
            fail("Received message is not valid JSON: " + message);
        }
    }

    @Then("{word} received message JSON path {string} should be {string}")
    public void receivedMessageJsonPathShouldBe(String agentName, String jsonPath, String expectedValue) {
        String json = (String) scenarioContext.getContext("lastReceivedJson");
        assertNotNull(json, "No JSON message found in context");
        try {
            JsonNode root = mapper.readTree(json);
            JsonNode node = root.at(jsonPath);
            String actualValue = node.asText();
            assertEquals(actualValue, expectedValue,
                    "JSON path '" + jsonPath + "' expected '" + expectedValue + "' but was '" + actualValue + "'");
            log.info("Agent {} JSON path '{}' = '{}'", agentName, jsonPath, actualValue);
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse JSON: " + e.getMessage(), e);
        }
    }
}
