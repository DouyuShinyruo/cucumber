package io.github.shinyruo.hellocucumber.agent;

import io.github.shinyruo.hellocucumber.fw.PropertiesHandler;
import lombok.extern.log4j.Log4j2;
import com.google.inject.Inject;
import com.google.inject.Singleton;

import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;

@Log4j2
@Singleton
public class AgentManager {
    private final ConcurrentHashMap<String, Agent> agentMap;

    private final PropertiesHandler propertiesHandler;

    @Inject
    private AgentManager(PropertiesHandler propertiesHandler) {
        this.agentMap = new ConcurrentHashMap<>();
        this.propertiesHandler = propertiesHandler;
        propertiesHandler.addReloadListener(profile -> {
            log.info("Configuration reloaded, rebuilding all agents for profile: {}", profile);
            cleanup();
        });
    }

    public Agent getOrCreateAgent(String agentName) {
        return agentMap.computeIfAbsent(agentName, this::createAgentInstance);
    }

    private Agent createAgentInstance(String agentName) {
        final Properties properties = propertiesHandler.getAgentProperties(agentName);
        final String className = propertiesHandler.getAgentClassName(agentName);
        try {
            Class<?> clazz = Class.forName(className);
            return (Agent) clazz.getConstructor(String.class, Properties.class).newInstance(agentName, properties);
        } catch (Exception e) {
            log.error("Failed to create agent instance for class:{}", properties.getProperty("class"), e);
            return null;
        }
    }

    public void cleanup() {
        agentMap.forEach((name, agent) -> {
            try {
                agent.cleanup();
            } catch (Exception e) {
                log.error("Error during cleanup of agent: {}", name, e);
            }
        });
        agentMap.clear();
    }
}
