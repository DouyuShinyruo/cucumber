package io.github.shinyruo.hellocucumber.web.dto;

import java.util.Map;

public class AgentDto {
    private String name;
    private String className;
    private Map<String, String> properties;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }
    public Map<String, String> getProperties() { return properties; }
    public void setProperties(Map<String, String> properties) { this.properties = properties; }
}
