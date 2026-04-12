package io.github.shinyruo.hellocucumber.web;

import io.github.shinyruo.hellocucumber.web.dto.AgentDto;
import io.github.shinyruo.hellocucumber.web.dto.FeatureDto;
import io.github.shinyruo.hellocucumber.web.dto.ScenarioDto;
import io.cucumber.core.gherkin.Feature;
import io.cucumber.core.gherkin.messages.GherkinMessagesFeatureParser;
import io.cucumber.plugin.event.Node;
import io.javalin.http.Context;
import lombok.extern.log4j.Log4j2;
import org.yaml.snakeyaml.Yaml;

import java.io.File;
import java.io.FileInputStream;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

@Log4j2
public class FeatureService {

    private static final String FEATURES_DIR = "src/main/resources/features";

    public void listFeatures(Context ctx) {
        try {
            List<FeatureDto> features = new ArrayList<>();
            File featuresDir = new File(FEATURES_DIR);
            if (!featuresDir.exists() || !featuresDir.isDirectory()) {
                ctx.json(Map.of("features", features));
                return;
            }

            File[] files = featuresDir.listFiles((dir, name) -> name.endsWith(".feature"));
            if (files == null) {
                ctx.json(Map.of("features", features));
                return;
            }

            GherkinMessagesFeatureParser parser = new GherkinMessagesFeatureParser();
            for (File file : files) {
                try {
                    URI uri = file.toURI();
                    Optional<Feature> feature = parser.parse(uri, new FileInputStream(file), UUID::randomUUID);
                    if (feature.isPresent()) {
                        features.add(toFeatureDto(file.getName(), feature.get()));
                    }
                } catch (Exception e) {
                    log.error("Failed to parse feature file: {}", file.getName(), e);
                }
            }

            ctx.json(Map.of("features", features));
        } catch (Exception e) {
            log.error("Failed to list features", e);
            ctx.status(500).json(Map.of("error", e.getMessage()));
        }
    }

    public void getFeature(Context ctx) {
        String name = ctx.pathParam("name");
        try {
            Path path = Paths.get(FEATURES_DIR, name);
            if (!Files.exists(path)) {
                ctx.status(404).json(Map.of("error", "Feature not found: " + name));
                return;
            }
            String content = Files.readString(path);
            ctx.json(Map.of("uri", name, "content", content));
        } catch (Exception e) {
            ctx.status(500).json(Map.of("error", e.getMessage()));
        }
    }

    public void listAgents(Context ctx) {
        try {
            File profilesFile = new File("src/main/resources/profiles/local.yml");
            Yaml yaml = new Yaml();
            Map<String, Object> yamlMap = yaml.load(Files.newBufferedReader(profilesFile.toPath()));
            @SuppressWarnings("unchecked")
            Map<String, Object> agents = (Map<String, Object>) yamlMap.get("Agents");

            List<AgentDto> agentDtos = new ArrayList<>();
            for (Map.Entry<String, Object> entry : agents.entrySet()) {
                @SuppressWarnings("unchecked")
                Map<String, Object> agentConfig = (Map<String, Object>) entry.getValue();
                AgentDto dto = new AgentDto();
                dto.setName(entry.getKey());
                dto.setClassName((String) agentConfig.get("class"));

                Map<String, String> props = new LinkedHashMap<>();
                for (Map.Entry<String, Object> prop : agentConfig.entrySet()) {
                    if (!"class".equals(prop.getKey())) {
                        props.put(prop.getKey(), String.valueOf(prop.getValue()));
                    }
                }
                dto.setProperties(props);
                agentDtos.add(dto);
            }
            ctx.json(Map.of("agents", agentDtos));
        } catch (Exception e) {
            log.error("Failed to list agents", e);
            ctx.status(500).json(Map.of("error", e.getMessage()));
        }
    }

    private FeatureDto toFeatureDto(String fileName, Feature feature) {
        FeatureDto dto = new FeatureDto();
        dto.setUri(fileName);
        dto.setName(feature.getName().orElse("<unnamed>"));
        dto.setLine(feature.getLocation().getLine());
        dto.setContent(feature.getSource());

        List<ScenarioDto> scenarios = new ArrayList<>();
        for (Node child : feature.elements()) {
            collectScenarios(child, scenarios);
        }
        dto.setScenarios(scenarios);
        return dto;
    }

    private void collectScenarios(Node node, List<ScenarioDto> scenarios) {
        if (node instanceof Node.Scenario scenario) {
            scenarios.add(toScenarioDto(scenario.getName().orElse("<unnamed>"),
                    scenario.getLocation().getLine(),
                    scenario.getKeyword().orElse("Scenario")));
        } else if (node instanceof Node.ScenarioOutline outline) {
            for (Node child : outline.elements()) {
                collectScenarios(child, scenarios);
            }
        } else if (node instanceof Node.Examples examples) {
            for (Node child : examples.elements()) {
                collectScenarios(child, scenarios);
            }
        } else if (node instanceof Node.Example example) {
            scenarios.add(toScenarioDto(example.getName().orElse("<unnamed>"),
                    example.getLocation().getLine(),
                    "Example"));
        }
    }

    private ScenarioDto toScenarioDto(String name, int line, String keyword) {
        ScenarioDto dto = new ScenarioDto();
        dto.setName(name);
        dto.setLine(line);
        dto.setKeyword(keyword);
        dto.setTags(List.of());
        return dto;
    }
}
