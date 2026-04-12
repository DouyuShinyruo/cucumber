package io.github.shinyruo.hellocucumber.stepdefs;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.github.shinyruo.hellocucumber.agent.GrpcAgent;
import io.github.shinyruo.hellocucumber.stepdefs.common.BaseStepDefinition;
import lombok.extern.log4j.Log4j2;

import java.lang.reflect.Method;

import static org.testng.Assert.*;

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

    // --- RPC Call via Reflection ---

    @When("{word} calls method {string} on service {string} with request {string}")
    public void callMethod(String agentName, String methodName, String stubClass, String requestJson) {
        GrpcAgent agent = (GrpcAgent) agentManager.getOrCreateAgent(agentName);
        try {
            Class<?> clazz = Class.forName(stubClass);
            Object stub = agent.newBlockingStub(clazz);
            Object request = parseJsonRequest(stub, methodName, requestJson);
            Method method = findUnaryMethod(stub.getClass(), methodName);
            Object response = method.invoke(stub, request);
            scenarioContext.setContext("lastGrpcResponse", response);
            log.info("Agent {} called {}.{} with request: {}", agentName, stubClass, methodName, requestJson);
        } catch (Exception e) {
            log.error("gRPC call failed for agent {}", agentName, e);
            scenarioContext.setContext("lastGrpcError", e.getMessage());
            throw new RuntimeException("gRPC call failed: " + e.getMessage(), e);
        }
    }

    // --- Response Assertions ---

    @Then("{word} gRPC response should not be null")
    public void grpcResponseShouldNotBeNull(String agentName) {
        Object response = scenarioContext.getContext("lastGrpcResponse");
        assertNotNull(response, "gRPC response should not be null");
        log.info("Agent {} gRPC response is not null", agentName);
    }

    @Then("{word} gRPC response should contain {string}")
    public void grpcResponseShouldContain(String agentName, String expectedText) {
        Object response = scenarioContext.getContext("lastGrpcResponse");
        assertNotNull(response, "gRPC response is null");
        String responseStr = response.toString();
        assertTrue(responseStr.contains(expectedText),
                "gRPC response does not contain '" + expectedText + "'. Actual: " + responseStr);
        log.info("Agent {} gRPC response contains '{}'", agentName, expectedText);
    }

    // --- Error Assertions ---

    @Then("{word} should receive gRPC error containing {string}")
    public void shouldReceiveGrpcError(String agentName, String expectedErrorText) {
        String error = (String) scenarioContext.getContext("lastGrpcError");
        assertNotNull(error, "No gRPC error was recorded");
        assertTrue(error.contains(expectedErrorText),
                "gRPC error does not contain '" + expectedErrorText + "'. Actual: " + error);
        log.info("Agent {} received gRPC error containing '{}'", agentName, expectedErrorText);
    }

    // --- Helper Methods ---

    private Object parseJsonRequest(Object stub, String methodName, String json) throws Exception {
        // Find the request type by inspecting the stub's unary method parameter
        Method method = findUnaryMethod(stub.getClass(), methodName);
        Class<?> requestType = method.getParameterTypes()[0];
        // Try protobuf's JsonFormat parser
        try {
            Class<?> parserClass = Class.forName("com.google.protobuf.util.JsonFormat");
            Method parserMethod = parserClass.getMethod("parser");
            Object parser = parserMethod.invoke(null);
            Class<?> builderClass = Class.forName("com.google.protobuf.Message" + "$Builder");
            Method newBuilderMethod = requestType.getMethod("newBuilder");
            Object builder = newBuilderMethod.invoke(null);
            Method mergeMethod = parserClass.getMethod("merge", String.class, builderClass);
            mergeMethod.invoke(parser, json, builder);
            Method buildMethod = builderClass.getMethod("build");
            return buildMethod.invoke(builder);
        } catch (ClassNotFoundException e) {
            // If protobuf not available, fall back to simple constructor
            return requestType.getConstructor(String.class).newInstance(json);
        }
    }

    private Method findUnaryMethod(Class<?> stubClass, String methodName) throws NoSuchMethodException {
        for (Method method : stubClass.getMethods()) {
            if (method.getName().equals(methodName) && method.getParameterCount() == 1) {
                return method;
            }
        }
        throw new NoSuchMethodException("Method '" + methodName + "' not found in " + stubClass.getName());
    }
}
