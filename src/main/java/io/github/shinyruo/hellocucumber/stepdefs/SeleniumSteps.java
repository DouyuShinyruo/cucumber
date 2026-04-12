package io.github.shinyruo.hellocucumber.stepdefs;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.github.shinyruo.hellocucumber.agent.selenium.SeleniumAgent;
import io.github.shinyruo.hellocucumber.stepdefs.common.BaseStepDefinition;
import lombok.extern.log4j.Log4j2;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

import static org.testng.Assert.assertTrue;

@Log4j2
public class SeleniumSteps extends BaseStepDefinition {

    @Given("{word} has setup a driver for {browser}")
    public void aBrowserDriverIsSetup(String agentName, WebDriver browserDriver) {
        final SeleniumAgent seleniumAgent = (SeleniumAgent) agentManager.getOrCreateAgent(agentName);
        seleniumAgent.setupDriver(browserDriver);
        log.info("Agent {} has setup a driver for {}", agentName, browserDriver);
    }

    @Then("{word} guide to website {string}")
    public void guideToWebsite(String agentName, String url) {
        final String processedUrl = scenarioContext.processString(url);
        final SeleniumAgent seleniumAgent = (SeleniumAgent) agentManager.getOrCreateAgent(agentName);
        seleniumAgent.getDriver().get(processedUrl);
        log.info("Agent {} guide to website {}", agentName, url);
    }

    @Then("{word} get title of the page")
    public void getTitleOfThePage(String agentName) {
        final SeleniumAgent seleniumAgent = (SeleniumAgent) agentManager.getOrCreateAgent(agentName);
        final String title = seleniumAgent.getDriver().getTitle();
        log.info("Agent {} get title of the page: {}", agentName, title);
    }

    @Then("{word} was quit")
    public void quitDriver(String agentName) {
        final SeleniumAgent seleniumAgent = (SeleniumAgent) agentManager.getOrCreateAgent(agentName);
        seleniumAgent.quitDriver();
        log.info("Agent {} was quit", agentName);
    }

    @Then("{word} waits for element located by {locator} within {int} seconds")
    public void waitForElement(String agentName, By locator, int seconds) {
        final SeleniumAgent seleniumAgent = (SeleniumAgent) agentManager.getOrCreateAgent(agentName);
        WebElement element = seleniumAgent.waitFor(locator, Duration.ofSeconds(seconds));
        log.info("Agent {} waited for element: {}", agentName, locator);
        scenarioContext.setContext("lastElement", element);
    }

    @Then("{word} takes a screenshot and save as {string}")
    public void takeScreenshot(String agentName, String filename) {
        final SeleniumAgent seleniumAgent = (SeleniumAgent) agentManager.getOrCreateAgent(agentName);
        byte[] screenshot = seleniumAgent.takeScreenshot();
        try {
            Path dir = Path.of("screenshots");
            Files.createDirectories(dir);
            Path file = dir.resolve(filename);
            Files.write(file, screenshot);
            log.info("Agent {} screenshot saved to {}", agentName, file.toAbsolutePath());
        } catch (IOException e) {
            log.error("Failed to save screenshot for agent {}", agentName, e);
            throw new RuntimeException("Failed to save screenshot: " + e.getMessage(), e);
        }
    }

    @Then("{word} element located by {locator} should be displayed")
    public void elementShouldBeDisplayed(String agentName, By locator) {
        final SeleniumAgent seleniumAgent = (SeleniumAgent) agentManager.getOrCreateAgent(agentName);
        WebElement element = seleniumAgent.findElement(locator);
        assertTrue(element.isDisplayed(), "Element is not displayed: " + locator);
        log.info("Agent {} element {} is displayed", agentName, locator);
    }

    @Then("{word} element located by {locator} should contain text {string}")
    public void elementShouldContainText(String agentName, By locator, String expectedText) {
        final SeleniumAgent seleniumAgent = (SeleniumAgent) agentManager.getOrCreateAgent(agentName);
        String processedText = scenarioContext.processString(expectedText);
        WebElement element = seleniumAgent.findElement(locator);
        assertTrue(element.getText().contains(processedText),
                "Element text does not contain '" + processedText + "'. Actual: " + element.getText());
        log.info("Agent {} element {} contains text '{}'", agentName, locator, processedText);
    }
}
