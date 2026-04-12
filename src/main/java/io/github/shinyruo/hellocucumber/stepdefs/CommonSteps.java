package io.github.shinyruo.hellocucumber.stepdefs;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.github.shinyruo.hellocucumber.stepdefs.common.BaseStepDefinition;
import lombok.extern.log4j.Log4j2;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import static org.testng.Assert.*;

@Log4j2
public class CommonSteps extends BaseStepDefinition {

    private static final ObjectMapper mapper = new ObjectMapper();

    // --- Variable Operations ---

    @When("I store {string} as variable {string}")
    public void storeVariable(String value, String varName) {
        String processedValue = scenarioContext.processString(value);
        scenarioContext.setContext(varName, processedValue);
        log.info("Stored '{}' as variable '{}'", processedValue, varName);
    }

    @When("I generate random uuid and store as variable {string}")
    public void generateRandomUuid(String varName) {
        String uuid = UUID.randomUUID().toString();
        scenarioContext.setContext(varName, uuid);
        log.info("Generated UUID '{}' as variable '{}'", uuid, varName);
    }

    @When("I generate random email and store as variable {string}")
    public void generateRandomEmail(String varName) {
        String uuid = UUID.randomUUID().toString().substring(0, 8);
        String email = "test-" + uuid + "@example.com";
        scenarioContext.setContext(varName, email);
        log.info("Generated email '{}' as variable '{}'", email, varName);
    }

    // --- Wait Operations ---

    @When("I wait {int} seconds")
    public void waitSeconds(int seconds) {
        try {
            Thread.sleep(seconds * 1000L);
            log.info("Waited {} seconds", seconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Wait interrupted", e);
        }
    }

    // --- JSON Operations ---

    @Given("json string is:")
    public void jsonStringIs(String json) {
        scenarioContext.setContext("lastJson", json);
        log.info("Stored JSON string in context");
    }

    @Then("JSON path {string} should be {string}")
    public void jsonPathShouldBe(String jsonPath, String expectedValue) {
        String json = (String) scenarioContext.getContext("lastJson");
        assertNotNull(json, "No JSON string found in context. Use 'json string is:' first.");
        try {
            JsonNode root = mapper.readTree(json);
            JsonNode node = root.at(jsonPath);
            String actualValue = node.asText();
            assertEquals(actualValue, expectedValue,
                    "JSON path '" + jsonPath + "' expected '" + expectedValue + "' but was '" + actualValue + "'");
            log.info("JSON path '{}' is '{}'", jsonPath, actualValue);
        } catch (IOException e) {
            throw new RuntimeException("Failed to parse JSON: " + e.getMessage(), e);
        }
    }

    @Then("JSON path {string} should be {int}")
    public void jsonPathShouldBeInt(String jsonPath, int expectedValue) {
        String json = (String) scenarioContext.getContext("lastJson");
        assertNotNull(json, "No JSON string found in context. Use 'json string is:' first.");
        try {
            JsonNode root = mapper.readTree(json);
            JsonNode node = root.at(jsonPath);
            int actualValue = node.asInt();
            assertEquals(actualValue, expectedValue,
                    "JSON path '" + jsonPath + "' expected " + expectedValue + " but was " + actualValue);
            log.info("JSON path '{}' is {}", jsonPath, actualValue);
        } catch (IOException e) {
            throw new RuntimeException("Failed to parse JSON: " + e.getMessage(), e);
        }
    }

    @Then("JSON path {string} should be greater than {int}")
    public void jsonPathShouldBeGreaterThan(String jsonPath, int minValue) {
        String json = (String) scenarioContext.getContext("lastJson");
        assertNotNull(json, "No JSON string found in context. Use 'json string is:' first.");
        try {
            JsonNode root = mapper.readTree(json);
            JsonNode node = root.at(jsonPath);
            int actualValue = node.asInt();
            assertTrue(actualValue > minValue,
                    "JSON path '" + jsonPath + "' value " + actualValue + " is not greater than " + minValue);
            log.info("JSON path '{}' is {} (greater than {})", jsonPath, actualValue, minValue);
        } catch (IOException e) {
            throw new RuntimeException("Failed to parse JSON: " + e.getMessage(), e);
        }
    }

    @Then("JSON path {string} should exist")
    public void jsonPathShouldExist(String jsonPath) {
        String json = (String) scenarioContext.getContext("lastJson");
        assertNotNull(json, "No JSON string found in context. Use 'json string is:' first.");
        try {
            JsonNode root = mapper.readTree(json);
            JsonNode node = root.at(jsonPath);
            assertFalse(node.isMissingNode() && node.isNull(),
                    "JSON path '" + jsonPath + "' does not exist");
            log.info("JSON path '{}' exists", jsonPath);
        } catch (IOException e) {
            throw new RuntimeException("Failed to parse JSON: " + e.getMessage(), e);
        }
    }

    // --- File Operations ---

    @When("I create file {string} with content:")
    public void createFileWithContent(String filename, String content) {
        try {
            Path filePath = Path.of(filename);
            Files.createDirectories(filePath.getParent() != null ? filePath.getParent() : Path.of("."));
            Files.writeString(filePath, content);
            log.info("Created file '{}' with content", filename);
        } catch (IOException e) {
            throw new RuntimeException("Failed to create file: " + e.getMessage(), e);
        }
    }

    @Then("file {string} should exist")
    public void fileShouldExist(String filename) {
        assertTrue(Files.exists(Path.of(filename)),
                "File '" + filename + "' does not exist");
        log.info("File '{}' exists", filename);
    }

    @Then("file {string} should contain text {string}")
    public void fileShouldContainText(String filename, String expectedText) {
        try {
            String content = Files.readString(Path.of(filename));
            assertTrue(content.contains(expectedText),
                    "File '" + filename + "' does not contain '" + expectedText + "'");
            log.info("File '{}' contains text '{}'", filename, expectedText);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read file: " + e.getMessage(), e);
        }
    }

    // --- Store response JSON path ---

    @When("I store response JSON path {string} as variable {string}")
    public void storeResponseJsonPath(String jsonPath, String varName) {
        String json = (String) scenarioContext.getContext("lastJson");
        assertNotNull(json, "No JSON string found in context.");
        try {
            JsonNode root = mapper.readTree(json);
            JsonNode node = root.at(jsonPath);
            String value = node.isMissingNode() ? null : node.asText();
            scenarioContext.setContext(varName, value);
            log.info("Stored JSON path '{}' value '{}' as variable '{}'", jsonPath, value, varName);
        } catch (IOException e) {
            throw new RuntimeException("Failed to parse JSON: " + e.getMessage(), e);
        }
    }

    // --- Time Operations ---

    @When("I get current timestamp and store as variable {string}")
    public void getCurrentTimestamp(String varName) {
        String timestamp = String.valueOf(System.currentTimeMillis());
        scenarioContext.setContext(varName, timestamp);
        log.info("Stored current timestamp '{}' as variable '{}'", timestamp, varName);
    }

    @When("I add {int} days to variable {string} and store as {string}")
    public void addDaysToVariable(int days, String sourceVar, String targetVar) {
        Object sourceValue = scenarioContext.getContext(sourceVar);
        assertNotNull(sourceValue, "Variable '" + sourceVar + "' not found");
        try {
            long ts = Long.parseLong(sourceValue.toString());
            long newTs = ts + (days * 24L * 60 * 60 * 1000);
            scenarioContext.setContext(targetVar, String.valueOf(newTs));
            log.info("Added {} days to '{}', stored '{}' as '{}'", days, sourceVar, newTs, targetVar);
        } catch (NumberFormatException e) {
            throw new RuntimeException("Variable '" + sourceVar + "' value '" + sourceValue + "' is not a valid timestamp");
        }
    }
}
