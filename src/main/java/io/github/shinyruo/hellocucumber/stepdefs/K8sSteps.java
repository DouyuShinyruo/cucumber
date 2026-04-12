package io.github.shinyruo.hellocucumber.stepdefs;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.github.shinyruo.hellocucumber.agent.KubernetesAgent;
import io.github.shinyruo.hellocucumber.stepdefs.common.BaseStepDefinition;
import lombok.extern.log4j.Log4j2;

import static org.testng.Assert.*;

@Log4j2
public class K8sSteps extends BaseStepDefinition {

    @Given("{word} has connected to cluster")
    public void agentConnectedToCluster(String agentName) {
        KubernetesAgent agent = (KubernetesAgent) agentManager.getOrCreateAgent(agentName);
        assertNotNull(agent, "Kubernetes agent '" + agentName + "' not found");
        assertNotNull(agent.getClient(), "Kubernetes client is not initialized");
        log.info("Agent {} connected to Kubernetes cluster", agentName);
    }

    // --- Namespace Operations ---

    @When("{word} creates namespace {string}")
    public void createNamespace(String agentName, String namespace) {
        KubernetesAgent agent = (KubernetesAgent) agentManager.getOrCreateAgent(agentName);
        agent.createNamespace(namespace);
        log.info("Agent {} created namespace '{}'", agentName, namespace);
    }

    @Then("{word} namespace {string} should exist")
    public void namespaceShouldExist(String agentName, String namespace) {
        KubernetesAgent agent = (KubernetesAgent) agentManager.getOrCreateAgent(agentName);
        assertTrue(agent.namespaceExists(namespace),
                "Namespace '" + namespace + "' should exist");
        log.info("Agent {} namespace '{}' exists", agentName, namespace);
    }

    @Then("{word} namespace {string} should not exist")
    public void namespaceShouldNotExist(String agentName, String namespace) {
        KubernetesAgent agent = (KubernetesAgent) agentManager.getOrCreateAgent(agentName);
        assertFalse(agent.namespaceExists(namespace),
                "Namespace '" + namespace + "' should not exist");
        log.info("Agent {} namespace '{}' does not exist", agentName, namespace);
    }

    @Then("{word} namespace {string} should be in {string} status")
    public void namespaceShouldBeInStatus(String agentName, String namespace, String expectedStatus) {
        KubernetesAgent agent = (KubernetesAgent) agentManager.getOrCreateAgent(agentName);
        String actualStatus = agent.getNamespaceStatus(namespace);
        assertEquals(actualStatus, expectedStatus,
                "Namespace '" + namespace + "' expected status '" + expectedStatus + "' but was '" + actualStatus + "'");
        log.info("Agent {} namespace '{}' status is '{}'", agentName, namespace, actualStatus);
    }

    @When("{word} deletes namespace {string}")
    public void deleteNamespace(String agentName, String namespace) {
        KubernetesAgent agent = (KubernetesAgent) agentManager.getOrCreateAgent(agentName);
        agent.deleteNamespace(namespace);
        log.info("Agent {} deleted namespace '{}'", agentName, namespace);
    }

    // --- Pod Operations ---

    @When("{word} creates pod {string} in namespace {string} from image {string}")
    public void createPod(String agentName, String podName, String namespace, String image) {
        KubernetesAgent agent = (KubernetesAgent) agentManager.getOrCreateAgent(agentName);
        agent.createPod(namespace, podName, image);
        log.info("Agent {} created pod '{}' in namespace '{}' from image '{}'", agentName, podName, namespace, image);
    }

    @Then("{word} pod {string} in namespace {string} should be in {string} status within {int} seconds")
    public void podShouldBeInStatusWithin(String agentName, String podName, String namespace, String expectedStatus, int timeoutSeconds) {
        KubernetesAgent agent = (KubernetesAgent) agentManager.getOrCreateAgent(agentName);
        if ("running".equalsIgnoreCase(expectedStatus)) {
            boolean ready = agent.podReady(namespace, podName, timeoutSeconds);
            assertTrue(ready, "Pod '" + podName + "' not in Running status within " + timeoutSeconds + "s");
        } else {
            String actualStatus = agent.getPodStatus(namespace, podName);
            assertEquals(actualStatus, expectedStatus,
                    "Pod '" + podName + "' expected status '" + expectedStatus + "' but was '" + actualStatus + "'");
        }
        log.info("Agent {} pod '{}' in namespace '{}' is in '{}' status", agentName, podName, namespace, expectedStatus);
    }

    @When("{word} gets logs from pod {string} in namespace {string}")
    public void getPodLogs(String agentName, String podName, String namespace) {
        KubernetesAgent agent = (KubernetesAgent) agentManager.getOrCreateAgent(agentName);
        String logs = agent.getPodLogs(namespace, podName);
        scenarioContext.setContext("lastPodLogs", logs);
        log.info("Agent {} retrieved logs from pod '{}' in namespace '{}'", agentName, podName, namespace);
    }

    @Then("{word} pod logs should contain {string}")
    public void podLogsShouldContain(String agentName, String expectedText) {
        String logs = (String) scenarioContext.getContext("lastPodLogs");
        assertNotNull(logs, "No pod logs found in context. Use 'gets logs from pod' first.");
        assertTrue(logs.contains(expectedText),
                "Pod logs do not contain '" + expectedText + "'");
        log.info("Pod logs contain '{}'", expectedText);
    }

    @When("{word} deletes pod {string} in namespace {string}")
    public void deletePod(String agentName, String podName, String namespace) {
        KubernetesAgent agent = (KubernetesAgent) agentManager.getOrCreateAgent(agentName);
        agent.deletePod(namespace, podName);
        log.info("Agent {} deleted pod '{}' in namespace '{}'", agentName, podName, namespace);
    }
}
