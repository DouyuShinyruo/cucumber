package io.github.shinyruo.hellocucumber.fw;

import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import static org.testng.Assert.*;

public class ScenarioContextTest {

    private ScenarioContext scenarioContext;

    @BeforeMethod
    public void setUp() throws Exception {
        // Use reflection to create ScenarioContext with a mock PropertiesHandler
        // First, create the PropertiesHandler (constructor is private, use reflection)
        Constructor<PropertiesHandler> handlerConstructor = PropertiesHandler.class.getDeclaredConstructor();
        handlerConstructor.setAccessible(true);
        PropertiesHandler propertiesHandler = handlerConstructor.newInstance();

        // Get the properties field and set test properties
        Field propertiesField = PropertiesHandler.class.getDeclaredField("properties");
        propertiesField.setAccessible(true);

        Properties testProps = new Properties();
        testProps.setProperty("test.property", "testValue");
        testProps.setProperty("another.property", "anotherValue");
        propertiesField.set(propertiesHandler, testProps);

        // Now create ScenarioContext using reflection
        Constructor<ScenarioContext> contextConstructor = ScenarioContext.class.getDeclaredConstructor(PropertiesHandler.class);
        contextConstructor.setAccessible(true);
        scenarioContext = contextConstructor.newInstance(propertiesHandler);
    }

    @Test
    public void testProcessStringAtVariable() {
        // Set up a variable in context
        scenarioContext.setContext("myVar", "myValue");

        // Test @ variable substitution
        String result = scenarioContext.processString("@myVar");
        assertEquals(result, "myValue", "@variable should be replaced with context value");
    }

    @Test
    public void testProcessStringAtProperty() {
        // Test $ property substitution
        String result = scenarioContext.processString("$test.property");
        assertEquals(result, "testValue", "$property should be replaced with property value");
    }

    @Test
    public void testProcessStringLiteral() {
        // Test literal string (no substitution)
        String result = scenarioContext.processString("hello world");
        assertEquals(result, "hello world", "Literal string should remain unchanged");
    }

    @Test
    public void testSetAndGetContext() {
        // Test setting and getting context
        scenarioContext.setContext("key1", "value1");
        scenarioContext.setContext("key2", 123);

        assertEquals(scenarioContext.getContext("key1"), "value1");
        assertEquals(scenarioContext.getContext("key2"), 123);
    }

    @Test
    public void testCleanup() throws Exception {
        // Set up context
        scenarioContext.setContext("key1", "value1");
        scenarioContext.setContext("key2", "value2");

        // Verify context has values
        assertNotNull(scenarioContext.getContext("key1"));

        // Cleanup
        scenarioContext.cleanup();

        // Verify context is empty using reflection
        Field contextMapField = ScenarioContext.class.getDeclaredField("scenarioContextMap");
        contextMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        var contextMap = (Map<String, Object>) contextMapField.get(scenarioContext);

        assertTrue(contextMap.isEmpty(), "Context map should be empty after cleanup");
    }

    @Test
    public void testProcessStringAtVariableNotExists() {
        // Test accessing non-existent variable returns null instead of throwing NPE
        String result = scenarioContext.processString("@nonExistent");
        assertNull(result, "Non-existent variable should return null");
    }

    @Test
    public void testProcessStringPropertyNotExists() {
        // Test accessing non-existent property returns null
        String result = scenarioContext.processString("$nonExistent.property");
        assertNull(result, "Non-existent property should return null");
    }

    @Test
    public void testProcessStringAnotherProperty() {
        // Test another property substitution
        String result = scenarioContext.processString("$another.property");
        assertEquals(result, "anotherValue", "$property should be replaced with correct value");
    }

    @Test
    public void testSetContextOverwrite() {
        // Test overwriting context value
        scenarioContext.setContext("key", "value1");
        assertEquals(scenarioContext.getContext("key"), "value1");

        scenarioContext.setContext("key", "value2");
        assertEquals(scenarioContext.getContext("key"), "value2");
    }

    @Test
    public void testGetContextNonExistent() {
        // Test getting non-existent context returns null
        Object result = scenarioContext.getContext("nonExistentKey");
        assertNull(result, "Non-existent context key should return null");
    }
}
