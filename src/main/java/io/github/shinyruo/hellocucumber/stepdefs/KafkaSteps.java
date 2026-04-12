package io.github.shinyruo.hellocucumber.stepdefs;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Then;
import io.github.shinyruo.hellocucumber.agent.MessagingAgent;
import io.github.shinyruo.hellocucumber.stepdefs.common.BaseStepDefinition;
import lombok.extern.log4j.Log4j2;

import java.util.List;

import static org.testng.Assert.assertTrue;

@Log4j2
public class KafkaSteps extends BaseStepDefinition {

    @Then("{word} sends message {string}")
    public void sendMessage(String agentName, String message) {
        MessagingAgent agent = (MessagingAgent) agentManager.getOrCreateAgent(agentName);
        String processedMessage = scenarioContext.processString(message);
        agent.sendMessage(processedMessage);
        log.info("Agent {} sends message: {}", agentName, processedMessage);
    }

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
        assertTrue(message.contains(processedExpected),
                "Received message does not contain '" + processedExpected + "'. Actual: " + message);
        scenarioContext.setContext("lastReceivedMessage", message);
        log.info("Agent {} received message containing '{}'", agentName, processedExpected);
    }

    @Then("{word} sends messages")
    public void sendMessages(String agentName, DataTable dataTable) {
        MessagingAgent agent = (MessagingAgent) agentManager.getOrCreateAgent(agentName);
        List<String> messages = dataTable.asList();
        agent.sendMessages(messages);
        log.info("Agent {} sends {} messages", agentName, messages.size());
    }
}
