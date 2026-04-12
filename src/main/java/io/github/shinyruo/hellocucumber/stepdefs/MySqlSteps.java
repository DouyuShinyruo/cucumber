package io.github.shinyruo.hellocucumber.stepdefs;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.github.shinyruo.hellocucumber.agent.JDBCAgent;
import io.github.shinyruo.hellocucumber.stepdefs.common.BaseStepDefinition;
import lombok.extern.log4j.Log4j2;

import java.util.List;
import java.util.Map;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

@Log4j2
public class MySqlSteps extends BaseStepDefinition {

    @Given("{word} has connected to the database")
    public void connectToDatabase(String agentName) {
        JDBCAgent agent = (JDBCAgent) agentManager.getOrCreateAgent(agentName);
        agent.connect();
        log.info("Agent {} has connected to the database", agentName);
    }

    @Then("{word} disconnect from the database")
    public void disconnectFromDatabase(String agentName) {
        JDBCAgent agent = (JDBCAgent) agentManager.getOrCreateAgent(agentName);
        agent.disconnect();
        log.info("Agent {} disconnect from the database", agentName);
    }

    @Then("{word} executes query {string}")
    public void executeQuery(String agentName, String query) {
        JDBCAgent agent = (JDBCAgent) agentManager.getOrCreateAgent(agentName);
        List<Map<String, Object>> result = agent.queryForList(query);
        scenarioContext.setContext("lastQueryResult", result);
        log.info("Agent {} executes query, returned {} rows", agentName, result.size());
    }

    @Then("{word} executes update {string}")
    public void executeUpdate(String agentName, String query) {
        JDBCAgent agent = (JDBCAgent) agentManager.getOrCreateAgent(agentName);
        int affectedRows = agent.executeUpdate(query);
        scenarioContext.setContext("lastUpdateRows", affectedRows);
        log.info("Agent {} executes update, affected {} rows", agentName, affectedRows);
    }

    @Then("{word} query should return {int} rows")
    @SuppressWarnings("unchecked")
    public void queryShouldReturnRows(String agentName, int expectedRows) {
        List<Map<String, Object>> result = (List<Map<String, Object>>) scenarioContext.getContext("lastQueryResult");
        assertEquals(result.size(), expectedRows);
        log.info("Agent {} query returned {} rows, expected {}", agentName, result.size(), expectedRows);
    }

    @Then("{word} query result column {string} should contain {string}")
    @SuppressWarnings("unchecked")
    public void queryResultColumnShouldContain(String agentName, String column, String expectedValue) {
        List<Map<String, Object>> result = (List<Map<String, Object>>) scenarioContext.getContext("lastQueryResult");
        boolean found = result.stream()
                .anyMatch(row -> String.valueOf(row.get(column)).contains(expectedValue));
        assertTrue(found, "No row found where column '" + column + "' contains '" + expectedValue + "'");
        log.info("Agent {} query result column '{}' contains '{}'", agentName, column, expectedValue);
    }
}
