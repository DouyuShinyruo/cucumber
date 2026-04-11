package io.github.shinyruo.hellocucumber.web.dto;

import java.util.List;

public class ScenarioDto {
    private String name;
    private int line;
    private String keyword;
    private List<String> tags;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getLine() { return line; }
    public void setLine(int line) { this.line = line; }
    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }
    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = tags; }
}
