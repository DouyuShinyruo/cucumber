package io.github.shinyruo.hellocucumber.stepdefs;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.github.shinyruo.hellocucumber.agent.MongoAgent;
import io.github.shinyruo.hellocucumber.stepdefs.common.BaseStepDefinition;
import lombok.extern.log4j.Log4j2;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;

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
}
