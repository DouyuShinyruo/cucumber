package io.github.shinyruo.hellocucumber.fw;

import com.google.inject.Singleton;

import jakarta.inject.Inject;

import java.util.HashMap;
import java.util.Map;

@Singleton
public class ScenarioContext {

    private final Map<String, Object> scenarioContextMap;
    private final PropertiesHandler propertiesHandler;

    @Inject
    private ScenarioContext(PropertiesHandler propertiesHandler) {
        this.scenarioContextMap = new HashMap<>();
        this.propertiesHandler = propertiesHandler;
    }

    public String processString(String input) {
        return switch (input.charAt(0)) {
            case '@' -> {
                String variableName = input.substring(1);
                Object value = scenarioContextMap.get(variableName);
                yield value != null ? value.toString() : null;
            }
            case '$' -> {
                String propertyName = input.substring(1);
                yield propertiesHandler.getProperties().getProperty(propertyName);
            }
            default -> input;
        };
    }

    public void setContext(String key, Object value) {
        scenarioContextMap.put(key, value);
    }

    public Object getContext(String key) {
        return scenarioContextMap.get(key);
    }

    public void cleanup() {
        scenarioContextMap.clear();
    }
}