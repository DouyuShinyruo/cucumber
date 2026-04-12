package io.github.shinyruo.hellocucumber.web.dto;

import java.util.List;

public class FeatureDto {
    private String uri;
    private String name;
    private String description;
    private String content;
    private int line;
    private List<ScenarioDto> scenarios;

    public String getUri() { return uri; }
    public void setUri(String uri) { this.uri = uri; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public int getLine() { return line; }
    public void setLine(int line) { this.line = line; }
    public List<ScenarioDto> getScenarios() { return scenarios; }
    public void setScenarios(List<ScenarioDto> scenarios) { this.scenarios = scenarios; }
}
