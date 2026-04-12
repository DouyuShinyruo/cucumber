package io.github.shinyruo.hellocucumber.stepdefs;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.github.shinyruo.hellocucumber.agent.GrpcAgent;
import io.github.shinyruo.hellocucumber.stepdefs.common.BaseStepDefinition;
import lombok.extern.log4j.Log4j2;

import static org.testng.Assert.assertTrue;

@Log4j2
public class GrpcSteps extends BaseStepDefinition {

    @Given("{word} has connected to gRPC server at {word} port {int}")
    public void agentConnectsToGrpcServer(String agentName, String host, int port) {
        GrpcAgent agent = (GrpcAgent) agentManager.getOrCreateAgent(agentName);
        agent.connect(host, port);
        log.info("Agent {} connected to gRPC server at {}:{}", agentName, host, port);
    }

    @Then("{word} disconnect from gRPC server")
    public void agentDisconnectFromGrpcServer(String agentName) {
        GrpcAgent agent = (GrpcAgent) agentManager.getOrCreateAgent(agentName);
        agent.disconnect();
        log.info("Agent {} disconnected from gRPC server", agentName);
    }

    @Then("{word} should have an active connection")
    public void agentShouldHaveActiveConnection(String agentName) {
        GrpcAgent agent = (GrpcAgent) agentManager.getOrCreateAgent(agentName);
        assertTrue(agent.isActive(),
                "Agent " + agentName + " should have an active connection");
        log.info("Agent {} has an active connection", agentName);
    }
}
