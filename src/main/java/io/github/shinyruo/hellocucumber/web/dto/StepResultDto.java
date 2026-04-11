package io.github.shinyruo.hellocucumber.web.dto;

public class StepResultDto {
    private String type;
    private String name;
    private String keyword;
    private String text;
    private int line;
    private String status;
    private long duration;
    private String error;

    public static StepResultDto scenarioStart(String name, int line) {
        StepResultDto dto = new StepResultDto();
        dto.type = "SCENARIO_START";
        dto.name = name;
        dto.line = line;
        return dto;
    }

    public static StepResultDto step(String keyword, String text, int line, String status, long duration) {
        StepResultDto dto = new StepResultDto();
        dto.type = "STEP";
        dto.keyword = keyword;
        dto.text = text;
        dto.line = line;
        dto.status = status;
        dto.duration = duration;
        return dto;
    }

    public static StepResultDto scenarioEnd(String name, String status, long duration) {
        StepResultDto dto = new StepResultDto();
        dto.type = "SCENARIO_END";
        dto.name = name;
        dto.status = status;
        dto.duration = duration;
        return dto;
    }

    public static StepResultDto error(String message) {
        StepResultDto dto = new StepResultDto();
        dto.type = "ERROR";
        dto.error = message;
        return dto;
    }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public int getLine() { return line; }
    public void setLine(int line) { this.line = line; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public long getDuration() { return duration; }
    public void setDuration(long duration) { this.duration = duration; }
    public String getError() { return error; }
    public void setError(String error) { this.error = error; }
}
