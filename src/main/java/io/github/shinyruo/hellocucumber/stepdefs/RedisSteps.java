package io.github.shinyruo.hellocucumber.stepdefs;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.github.shinyruo.hellocucumber.agent.RedisAgent;
import io.github.shinyruo.hellocucumber.stepdefs.common.BaseStepDefinition;
import lombok.extern.log4j.Log4j2;
import redis.clients.jedis.params.SetParams;

import static org.testng.Assert.*;

@Log4j2
public class RedisSteps extends BaseStepDefinition {

    // --- String Operations ---

    @Given("{word} has connected to Redis")
    public void agentConnectedToRedis(String agentName) {
        RedisAgent agent = (RedisAgent) agentManager.getOrCreateAgent(agentName);
        assertNotNull(agent, "Redis agent '" + agentName + "' not found");
        log.info("Agent {} is connected to Redis", agentName);
    }

    @When("{word} sets key {string} to value {string}")
    public void setKeyValue(String agentName, String key, String value) {
        RedisAgent agent = (RedisAgent) agentManager.getOrCreateAgent(agentName);
        agent.setKey(key, value);
        log.info("Agent {} set key '{}' to '{}'", agentName, key, value);
    }

    @When("{word} sets key {string} to value {string} with TTL of {int} seconds")
    public void setKeyValueWithTtl(String agentName, String key, String value, int seconds) {
        RedisAgent agent = (RedisAgent) agentManager.getOrCreateAgent(agentName);
        agent.setKey(key, value, SetParams.setParams().ex(seconds));
        log.info("Agent {} set key '{}' to '{}' with TTL {}s", agentName, key, value, seconds);
    }

    @Then("{word} key {string} should have value {string}")
    public void keyShouldHaveValue(String agentName, String key, String expectedValue) {
        RedisAgent agent = (RedisAgent) agentManager.getOrCreateAgent(agentName);
        String actualValue = agent.getKey(key);
        assertEquals(actualValue, expectedValue,
                "Key '" + key + "' expected '" + expectedValue + "' but was '" + actualValue + "'");
        log.info("Agent {} key '{}' = '{}'", agentName, key, actualValue);
    }

    @Then("{word} key {string} should exist")
    public void keyShouldExist(String agentName, String key) {
        RedisAgent agent = (RedisAgent) agentManager.getOrCreateAgent(agentName);
        assertTrue(agent.keyExists(key), "Key '" + key + "' should exist");
        log.info("Agent {} key '{}' exists", agentName, key);
    }

    @Then("{word} key {string} should not exist")
    public void keyShouldNotExist(String agentName, String key) {
        RedisAgent agent = (RedisAgent) agentManager.getOrCreateAgent(agentName);
        assertFalse(agent.keyExists(key), "Key '" + key + "' should not exist");
        log.info("Agent {} key '{}' does not exist", agentName, key);
    }

    @When("{word} deletes key {string}")
    public void deleteKey(String agentName, String key) {
        RedisAgent agent = (RedisAgent) agentManager.getOrCreateAgent(agentName);
        agent.delKey(key);
        log.info("Agent {} deleted key '{}'", agentName, key);
    }

    // --- TTL Operations ---

    @Then("{word} key {string} should have TTL greater than {int}")
    public void keyShouldHaveTtlGreaterThan(String agentName, String key, int minTtl) {
        RedisAgent agent = (RedisAgent) agentManager.getOrCreateAgent(agentName);
        long ttl = agent.ttlKey(key);
        assertTrue(ttl > minTtl,
                "Key '" + key + "' TTL " + ttl + " is not greater than " + minTtl);
        log.info("Agent {} key '{}' TTL = {}s", agentName, key, ttl);
    }

    // --- Hash Operations ---

    @When("{word} sets hash {string} with field {string} to {string}")
    public void hsetKeyValue(String agentName, String key, String field, String value) {
        RedisAgent agent = (RedisAgent) agentManager.getOrCreateAgent(agentName);
        agent.hsetKey(key, field, value);
        log.info("Agent {} hset '{}'.{} = '{}'", agentName, key, field, value);
    }

    @Then("{word} hash {string} field {string} should be {string}")
    public void hgetFieldShouldBe(String agentName, String key, String field, String expectedValue) {
        RedisAgent agent = (RedisAgent) agentManager.getOrCreateAgent(agentName);
        String actualValue = agent.hgetKey(key, field);
        assertEquals(actualValue, expectedValue,
                "Hash '" + key + "' field '" + field + "' expected '" + expectedValue + "' but was '" + actualValue + "'");
        log.info("Agent {} hash '{}'.{} = '{}'", agentName, key, field, actualValue);
    }

    @When("{word} deletes hash {string} field {string}")
    public void hdelField(String agentName, String key, String field) {
        RedisAgent agent = (RedisAgent) agentManager.getOrCreateAgent(agentName);
        agent.hdelKey(key, field);
        log.info("Agent {} deleted hash '{}'.{}", agentName, key, field);
    }
}
