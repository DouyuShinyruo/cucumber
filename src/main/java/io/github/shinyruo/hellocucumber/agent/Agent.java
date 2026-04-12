package io.github.shinyruo.hellocucumber.agent;

import java.util.Properties;

public interface Agent {
    String getAgentName();

    Properties getProperties();

    default void cleanup() {}
}
