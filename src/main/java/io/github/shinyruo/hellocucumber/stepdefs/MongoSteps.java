package io.github.shinyruo.hellocucumber.stepdefs;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.github.shinyruo.hellocucumber.agent.MongoAgent;
import io.github.shinyruo.hellocucumber.stepdefs.common.BaseStepDefinition;
import lombok.extern.log4j.Log4j2;

import java.util.List;

import static org.testng.Assert.*;

@Log4j2
public class MongoSteps extends BaseStepDefinition {

    @Given("{word} has connected to MongoDB")
    public void connectToMongoDB(String agentName) {
        MongoAgent agent = (MongoAgent) agentManager.getOrCreateAgent(agentName);
        agent.connect();
        log.info("Agent {} has connected to MongoDB", agentName);
    }

    @Then("{word} disconnect from MongoDB")
    public void disconnectFromMongoDB(String agentName) {
        MongoAgent agent = (MongoAgent) agentManager.getOrCreateAgent(agentName);
        agent.disconnect();
        log.info("Agent {} disconnect from MongoDB", agentName);
    }

    @Then("{word} inserts document {string} into collection {string} in database {string}")
    public void insertDocument(String agentName, String jsonDocument, String collectionName, String dbName) {
        MongoAgent agent = (MongoAgent) agentManager.getOrCreateAgent(agentName);
        String insertedId = agent.insertOne(dbName, collectionName, jsonDocument);
        scenarioContext.setContext("lastInsertedId", insertedId);
        log.info("Agent {} inserted document into {}.{} with id: {}", agentName, dbName, collectionName, insertedId);
    }

    @Then("{word} should find document in collection {string} in database {string} matching {string}")
    public void findDocument(String agentName, String collectionName, String dbName, String jsonFilter) {
        MongoAgent agent = (MongoAgent) agentManager.getOrCreateAgent(agentName);
        String result = agent.findOne(dbName, collectionName, jsonFilter);
        scenarioContext.setContext("lastFoundDocument", result);
        assertNotNull(result, "No document found matching filter: " + jsonFilter);
        log.info("Agent {} found document in {}.{} matching filter: {}", agentName, dbName, collectionName, jsonFilter);
    }

    @Then("{word} collection {string} in database {string} should have {int} documents")
    public void countDocuments(String agentName, String collectionName, String dbName, int expectedCount) {
        MongoAgent agent = (MongoAgent) agentManager.getOrCreateAgent(agentName);
        long actualCount = agent.countDocuments(dbName, collectionName);
        assertEquals(actualCount, expectedCount,
                String.format("Expected %d documents in %s.%s, but found %d", expectedCount, dbName, collectionName, actualCount));
        log.info("Agent {} verified collection {}.{} has {} documents", agentName, dbName, collectionName, actualCount);
    }

    @Then("{word} deletes document from collection {string} in database {string} matching {string}")
    public void deleteDocument(String agentName, String collectionName, String dbName, String jsonFilter) {
        MongoAgent agent = (MongoAgent) agentManager.getOrCreateAgent(agentName);
        long deletedCount = agent.deleteOne(dbName, collectionName, jsonFilter);
        scenarioContext.setContext("lastDeletedCount", deletedCount);
        log.info("Agent {} deleted {} document(s) from {}.{} matching filter: {}", agentName, deletedCount, dbName, collectionName, jsonFilter);
    }

    // --- Update Operations ---

    @When("{word} updates document in collection {string} in database {string} matching {string} with {string}")
    public void updateDocument(String agentName, String collectionName, String dbName, String jsonFilter, String jsonUpdate) {
        MongoAgent agent = (MongoAgent) agentManager.getOrCreateAgent(agentName);
        long modifiedCount = agent.updateOne(dbName, collectionName, jsonFilter, jsonUpdate);
        scenarioContext.setContext("lastModifiedCount", modifiedCount);
        log.info("Agent {} updated {} document(s) in {}.{} matching filter: {}", agentName, modifiedCount, dbName, collectionName, jsonFilter);
    }

    @Then("{word} should have modified {int} documents")
    public void shouldHaveModifiedDocuments(String agentName, int expectedCount) {
        Long modifiedCount = (Long) scenarioContext.getContext("lastModifiedCount");
        assertNotNull(modifiedCount, "No update was performed");
        assertEquals(modifiedCount.longValue(), expectedCount,
                "Expected " + expectedCount + " modified documents, but was " + modifiedCount);
        log.info("Agent {} modified {} documents", agentName, modifiedCount);
    }

    // --- Aggregation ---

    @When("{word} performs aggregation on collection {string} in database {string} with pipeline:")
    public void aggregate(String agentName, String collectionName, String dbName, String pipelineJson) {
        MongoAgent agent = (MongoAgent) agentManager.getOrCreateAgent(agentName);
        List<String> results = agent.aggregate(dbName, collectionName, pipelineJson);
        scenarioContext.setContext("lastAggregationResult", results);
        log.info("Agent {} aggregation on {}.{} returned {} results", agentName, dbName, collectionName, results.size());
    }

    @Then("{word} aggregation result should have {int} documents")
    @SuppressWarnings("unchecked")
    public void aggregationResultShouldHaveDocuments(String agentName, int expectedCount) {
        List<String> results = (List<String>) scenarioContext.getContext("lastAggregationResult");
        assertNotNull(results, "No aggregation result found");
        assertEquals(results.size(), expectedCount,
                "Expected " + expectedCount + " aggregation results, but got " + results.size());
        log.info("Agent {} aggregation returned {} results", agentName, results.size());
    }

    // --- Sorted Find ---

    @When("{word} finds documents in collection {string} in database {string} matching {string} sorted by {string}")
    public void findWithSort(String agentName, String collectionName, String dbName, String jsonFilter, String sortJson) {
        MongoAgent agent = (MongoAgent) agentManager.getOrCreateAgent(agentName);
        List<String> results = agent.findWithSort(dbName, collectionName, jsonFilter, sortJson);
        scenarioContext.setContext("lastFindResult", results);
        log.info("Agent {} found {} sorted documents in {}.{}", agentName, results.size(), dbName, collectionName);
    }

    @Then("{word} find result should have {int} documents")
    @SuppressWarnings("unchecked")
    public void findResultShouldHaveDocuments(String agentName, int expectedCount) {
        List<String> results = (List<String>) scenarioContext.getContext("lastFindResult");
        assertNotNull(results, "No find result found");
        assertEquals(results.size(), expectedCount,
                "Expected " + expectedCount + " documents, but got " + results.size());
    }
}
