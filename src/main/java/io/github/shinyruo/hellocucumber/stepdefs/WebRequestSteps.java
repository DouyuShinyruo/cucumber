package io.github.shinyruo.hellocucumber.stepdefs;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.github.shinyruo.hellocucumber.agent.WebRequestAgent;
import io.github.shinyruo.hellocucumber.stepdefs.common.BaseStepDefinition;
import io.restassured.http.Method;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import lombok.extern.log4j.Log4j2;

import java.util.Map;

import static org.testng.Assert.*;

@Log4j2
public class WebRequestSteps extends BaseStepDefinition {

    @Given("{word} sets the request header")
    public void setRequestHeader(String agentName, Map<String, String> headers) {
        final WebRequestAgent webRequestAgent = (WebRequestAgent) agentManager.getOrCreateAgent(agentName);
        headers.forEach(webRequestAgent::setHeader);
    }

    @Given("{word} sets the request body")
    public void setRequestBody(String agentName, String body) {
        final WebRequestAgent webRequestAgent = (WebRequestAgent) agentManager.getOrCreateAgent(agentName);
        final String processedBody = scenarioContext.processString(body);
        webRequestAgent.setBody(processedBody);
    }

    // --- Authentication ---

    @Given("{word} sets the authorization header to Bearer {string}")
    public void setBearerToken(String agentName, String token) {
        final WebRequestAgent webRequestAgent = (WebRequestAgent) agentManager.getOrCreateAgent(agentName);
        String processedToken = scenarioContext.processString(token);
        webRequestAgent.setHeader("Authorization", "Bearer " + processedToken);
        log.info("Agent {} set Bearer token", agentName);
    }

    @Given("{word} sets the basic auth with username {string} and password {string}")
    public void setBasicAuth(String agentName, String username, String password) {
        final WebRequestAgent webRequestAgent = (WebRequestAgent) agentManager.getOrCreateAgent(agentName);
        String processedUsername = scenarioContext.processString(username);
        String processedPassword = scenarioContext.processString(password);
        webRequestAgent.setHeader("Authorization",
                "Basic " + java.util.Base64.getEncoder().encodeToString(
                        (processedUsername + ":" + processedPassword).getBytes()));
        log.info("Agent {} set Basic auth for user '{}'", agentName, processedUsername);
    }

    // --- Request ---

    @Then("{word} send a {httpMethod} request to {string}")
    public void sendRequestTo(String agentName, Method httpMethod, String url) {
        final WebRequestAgent webRequestAgent = (WebRequestAgent) agentManager.getOrCreateAgent(agentName);
        final String processedUrl = scenarioContext.processString(url);
        webRequestAgent.sendRequest(httpMethod, processedUrl);
        // Store response body as JSON for downstream steps
        Response response = webRequestAgent.getResponse();
        scenarioContext.setContext("lastJson", response.getBody().asString());
    }

    // --- Status Code Assertions ---

    @Then("{word} should receive a response with status code {int}")
    public void verifyResponseStatusCode(String agentName, int statusCode) {
        final WebRequestAgent webRequestAgent = (WebRequestAgent) agentManager.getOrCreateAgent(agentName);
        final Response response = webRequestAgent.getResponse();
        assertEquals(statusCode, response.getStatusCode());
    }

    // --- Body Assertions ---

    @Then("{word} receive a response with body {string}")
    public void verifyResponseBody(String agentName, String expectedBody) {
        final WebRequestAgent webRequestAgent = (WebRequestAgent) agentManager.getOrCreateAgent(agentName);
        final Response response = webRequestAgent.getResponse();
        final String processedExpectedBody = scenarioContext.processString(expectedBody);
        assertEquals(processedExpectedBody, response.getBody().asString());
    }

    @Then("{word} receive a response with body contains {int}")
    public void verifyResponseBodyContains(String agentName, int expectedStatusCode) {
        final WebRequestAgent webRequestAgent = (WebRequestAgent) agentManager.getOrCreateAgent(agentName);
        final Response response = webRequestAgent.getResponse();
        assertEquals(expectedStatusCode, response.getStatusCode());
    }

    @Then("{word} receive a response with body contains {string}")
    public void verifyResponseBodyContains(String agentName, String expectedBody) {
        final WebRequestAgent webRequestAgent = (WebRequestAgent) agentManager.getOrCreateAgent(agentName);
        final Response response = webRequestAgent.getResponse();
        final String processedExpectedBody = scenarioContext.processString(expectedBody);
        assertTrue(response.getBody().asString().contains(processedExpectedBody));
    }

    // --- JSON Path Assertions ---

    @Then("{word} response JSON path {string} should be {string}")
    public void responseJsonPathShouldBe(String agentName, String jsonPath, String expectedValue) {
        final WebRequestAgent webRequestAgent = (WebRequestAgent) agentManager.getOrCreateAgent(agentName);
        final Response response = webRequestAgent.getResponse();
        JsonPath jp = response.jsonPath();
        String actualValue = jp.getString(jsonPath);
        assertEquals(actualValue, expectedValue,
                "JSON path '" + jsonPath + "' expected '" + expectedValue + "' but was '" + actualValue + "'");
        log.info("Agent {} JSON path '{}' = '{}'", agentName, jsonPath, actualValue);
    }

    @Then("{word} response JSON path {string} should be {int}")
    public void responseJsonPathShouldBeInt(String agentName, String jsonPath, int expectedValue) {
        final WebRequestAgent webRequestAgent = (WebRequestAgent) agentManager.getOrCreateAgent(agentName);
        final Response response = webRequestAgent.getResponse();
        JsonPath jp = response.jsonPath();
        int actualValue = jp.getInt(jsonPath);
        assertEquals(actualValue, expectedValue,
                "JSON path '" + jsonPath + "' expected " + expectedValue + " but was " + actualValue);
        log.info("Agent {} JSON path '{}' = {}", agentName, jsonPath, actualValue);
    }

    // --- Header Assertions ---

    @Then("{word} response header {string} should be {string}")
    public void responseHeaderShouldBe(String agentName, String headerName, String expectedValue) {
        final WebRequestAgent webRequestAgent = (WebRequestAgent) agentManager.getOrCreateAgent(agentName);
        final Response response = webRequestAgent.getResponse();
        String actualValue = response.getHeader(headerName);
        assertEquals(actualValue, expectedValue,
                "Header '" + headerName + "' expected '" + expectedValue + "' but was '" + actualValue + "'");
        log.info("Agent {} header '{}' = '{}'", agentName, headerName, actualValue);
    }

    @Then("{word} response header {string} should contain {string}")
    public void responseHeaderShouldContain(String agentName, String headerName, String expectedText) {
        final WebRequestAgent webRequestAgent = (WebRequestAgent) agentManager.getOrCreateAgent(agentName);
        final Response response = webRequestAgent.getResponse();
        String actualValue = response.getHeader(headerName);
        assertNotNull(actualValue, "Header '" + headerName + "' not found in response");
        assertTrue(actualValue.contains(expectedText),
                "Header '" + headerName + "' value '" + actualValue + "' does not contain '" + expectedText + "'");
        log.info("Agent {} header '{}' contains '{}'", agentName, headerName, expectedText);
    }

    // --- Response Time ---

    @Then("{word} response time should be less than {int} milliseconds")
    public void responseTimeShouldBeLessThan(String agentName, int maxMillis) {
        final WebRequestAgent webRequestAgent = (WebRequestAgent) agentManager.getOrCreateAgent(agentName);
        final Response response = webRequestAgent.getResponse();
        long responseTime = response.getTime();
        assertTrue(responseTime < maxMillis,
                "Response time " + responseTime + "ms is not less than " + maxMillis + "ms");
        log.info("Agent {} response time: {}ms", agentName, responseTime);
    }
}
