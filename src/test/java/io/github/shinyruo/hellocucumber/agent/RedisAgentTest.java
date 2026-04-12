package io.github.shinyruo.hellocucumber.agent;

import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.Properties;

import static org.testng.Assert.*;

public class RedisAgentTest {

    private Properties properties;

    @BeforeMethod
    public void setUp() {
        properties = new Properties();
        properties.setProperty("host", "localhost");
        properties.setProperty("port", "6379");
        properties.setProperty("user", "");
        properties.setProperty("password", "");
        properties.setProperty("maxTotal", "10");
        properties.setProperty("maxIdle", "5");
        properties.setProperty("minIdle", "1");
    }

    @Test(enabled = false)
    public void testRedisAgentConnectionWithRealRedis() {
        // This test requires a real Redis instance running
        // Enable this test only when Redis is available
        RedisAgent agent = new RedisAgent("testRedis", properties);

        // Test basic operations
        agent.setKey("testKey", "testValue");
        String value = agent.getKey("testKey");
        assertEquals(value, "testValue");

        assertTrue(agent.keyExists("testKey"));
        agent.delKey("testKey");
        assertFalse(agent.keyExists("testKey"));

        agent.cleanup();
    }

    @Test
    public void testRedisAgentConstructorWithDefaults() {
        Properties minimalProps = new Properties();
        RedisAgent agent = new RedisAgent("testRedis", minimalProps);

        assertEquals(agent.getHost(), RedisAgent.DEFAULT_HOST);
        assertEquals(agent.getPort(), RedisAgent.DEFAULT_PORT);

        agent.cleanup();
    }

    @Test
    public void testRedisAgentConstructorWithCustomProperties() {
        properties.setProperty("host", "redis.example.com");
        properties.setProperty("port", "6380");

        RedisAgent agent = new RedisAgent("testRedis", properties);

        assertEquals(agent.getHost(), "redis.example.com");
        assertEquals(agent.getPort(), 6380);

        agent.cleanup();
    }

    @Test
    public void testRedisAgentConnectionPoolConfig() {
        properties.setProperty("maxTotal", "20");
        properties.setProperty("maxIdle", "10");
        properties.setProperty("minIdle", "2");

        RedisAgent agent = new RedisAgent("testRedis", properties);

        assertNotNull(agent.getConnectionPoolConfig());
        assertEquals(agent.getConnectionPoolConfig().getMaxTotal(), 20);
        assertEquals(agent.getConnectionPoolConfig().getMaxIdle(), 10);
        assertEquals(agent.getConnectionPoolConfig().getMinIdle(), 2);

        agent.cleanup();
    }

    @Test
    public void testRedisAgentDefaultConstants() {
        assertEquals(RedisAgent.DEFAULT_HOST, "127.0.0.1");
        assertEquals(RedisAgent.DEFAULT_PORT, 6379);
        // These constants use GenericObjectPoolConfig defaults
        assertTrue(RedisAgent.DEFAULT_MAX_TOTAL > 0);
        assertTrue(RedisAgent.DEFAULT_MAX_IDLE >= 0);
        assertTrue(RedisAgent.DEFAULT_MIN_IDLE >= 0);
    }

    @Test
    public void testRedisAgentCleanup() {
        RedisAgent agent = new RedisAgent("testRedis", properties);

        // Cleanup should not throw exception
        try {
            agent.cleanup();
        } catch (Exception e) {
            fail("cleanup() should not throw exception: " + e.getMessage());
        }
    }
}
