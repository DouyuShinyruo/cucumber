package io.github.shinyruo.hellocucumber.stepdefs;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.github.shinyruo.hellocucumber.agent.JDBCAgent;
import io.github.shinyruo.hellocucumber.stepdefs.common.BaseStepDefinition;
import lombok.extern.log4j.Log4j2;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.testng.Assert.*;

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

    // --- Basic Query/Update ---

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

    // --- Parameterized Query ---

    @Then("{word} executes query {string} with parameters {string}")
    public void executeQueryWithParams(String agentName, String query, String paramsStr) {
        JDBCAgent agent = (JDBCAgent) agentManager.getOrCreateAgent(agentName);
        Object[] params = parseParams(paramsStr);
        List<Map<String, Object>> result = agent.queryForList(query, params);
        scenarioContext.setContext("lastQueryResult", result);
        log.info("Agent {} executes parameterized query, returned {} rows", agentName, result.size());
    }

    @Then("{word} executes update {string} with parameters {string}")
    public void executeUpdateWithParams(String agentName, String query, String paramsStr) {
        JDBCAgent agent = (JDBCAgent) agentManager.getOrCreateAgent(agentName);
        Object[] params = parseParams(paramsStr);
        int affectedRows = agent.executeUpdate(query, params);
        scenarioContext.setContext("lastUpdateRows", affectedRows);
        log.info("Agent {} executes parameterized update, affected {} rows", agentName, affectedRows);
    }

    // --- Transaction ---

    @When("{word} begins transaction")
    public void beginTransaction(String agentName) {
        JDBCAgent agent = (JDBCAgent) agentManager.getOrCreateAgent(agentName);
        agent.beginTransaction();
        log.info("Agent {} begins transaction", agentName);
    }

    @When("{word} commits transaction")
    public void commitTransaction(String agentName) {
        JDBCAgent agent = (JDBCAgent) agentManager.getOrCreateAgent(agentName);
        agent.commitTransaction();
        log.info("Agent {} commits transaction", agentName);
    }

    @When("{word} rolls back transaction")
    public void rollbackTransaction(String agentName) {
        JDBCAgent agent = (JDBCAgent) agentManager.getOrCreateAgent(agentName);
        agent.rollbackTransaction();
        log.info("Agent {} rolls back transaction", agentName);
    }

    // --- Batch Operations ---

    @Then("{word} executes batch insert {string}")
    public void executeBatchInsert(String agentName, String query, DataTable dataTable) {
        JDBCAgent agent = (JDBCAgent) agentManager.getOrCreateAgent(agentName);
        List<Object[]> paramsList = new ArrayList<>();
        for (Map<String, String> row : dataTable.asMaps()) {
            paramsList.add(row.values().toArray());
        }
        int[] results = agent.executeBatch(query, paramsList);
        int totalAffected = 0;
        for (int r : results) {
            totalAffected += r;
        }
        scenarioContext.setContext("lastUpdateRows", totalAffected);
        log.info("Agent {} batch inserted {} rows", agentName, totalAffected);
    }

    // --- Assertions ---

    @Then("{word} query should return {int} rows")
    @SuppressWarnings("unchecked")
    public void queryShouldReturnRows(String agentName, int expectedRows) {
        List<Map<String, Object>> result = (List<Map<String, Object>>) scenarioContext.getContext("lastQueryResult");
        assertNotNull(result, "No query result found");
        assertEquals(result.size(), expectedRows);
        log.info("Agent {} query returned {} rows, expected {}", agentName, result.size(), expectedRows);
    }

    @Then("{word} query result column {string} should contain {string}")
    @SuppressWarnings("unchecked")
    public void queryResultColumnShouldContain(String agentName, String column, String expectedValue) {
        List<Map<String, Object>> result = (List<Map<String, Object>>) scenarioContext.getContext("lastQueryResult");
        assertNotNull(result, "No query result found");
        boolean found = result.stream()
                .anyMatch(row -> String.valueOf(row.get(column)).contains(expectedValue));
        assertTrue(found, "No row found where column '" + column + "' contains '" + expectedValue + "'");
        log.info("Agent {} query result column '{}' contains '{}'", agentName, column, expectedValue);
    }

    @Then("{word} query result column {string} should be null")
    @SuppressWarnings("unchecked")
    public void queryResultColumnShouldBeNull(String agentName, String column) {
        List<Map<String, Object>> result = (List<Map<String, Object>>) scenarioContext.getContext("lastQueryResult");
        assertNotNull(result, "No query result found");
        assertFalse(result.isEmpty(), "Query result is empty");
        Object value = result.get(0).get(column);
        assertNull(value, "Column '" + column + "' should be null but was '" + value + "'");
        log.info("Agent {} query result column '{}' is null", agentName, column);
    }

    @Then("{word} should have affected {int} rows")
    public void shouldHaveAffectedRows(String agentName, int expectedRows) {
        Integer affectedRows = (Integer) scenarioContext.getContext("lastUpdateRows");
        assertNotNull(affectedRows, "No update was performed");
        assertEquals(affectedRows.intValue(), expectedRows,
                "Expected " + expectedRows + " affected rows, but was " + affectedRows);
        log.info("Agent {} affected {} rows", agentName, affectedRows);
    }

    // --- Helper ---

    private Object[] parseParams(String paramsStr) {
        // Simple comma-separated params parsing
        String[] parts = paramsStr.split(",");
        Object[] params = new Object[parts.length];
        for (int i = 0; i < parts.length; i++) {
            String trimmed = parts[i].trim();
            try {
                params[i] = Integer.parseInt(trimmed);
            } catch (NumberFormatException e1) {
                try {
                    params[i] = Double.parseDouble(trimmed);
                } catch (NumberFormatException e2) {
                    params[i] = trimmed;
                }
            }
        }
        return params;
    }
}
