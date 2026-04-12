package io.github.shinyruo.hellocucumber.stepdefs;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.github.shinyruo.hellocucumber.agent.AppiumAgent;
import io.github.shinyruo.hellocucumber.stepdefs.common.BaseStepDefinition;
import io.appium.java_client.AppiumDriver;
import lombok.extern.log4j.Log4j2;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

import static org.testng.Assert.assertTrue;

@Log4j2
public class AppiumSteps extends BaseStepDefinition {

    @Given("{word} has setup a driver for {word}")
    public void setupAppiumDriver(String agentName, String platformName) {
        final AppiumAgent appiumAgent = (AppiumAgent) agentManager.getOrCreateAgent(agentName);
        // Note: Driver creation is handled externally based on platformName (ios/android)
        // This step assumes the driver is injected via dependency injection or external setup
        log.info("Agent {} has setup a driver for platform {}", agentName, platformName);
    }

    public void setupAppiumDriver(String agentName, AppiumDriver driver) {
        final AppiumAgent appiumAgent = (AppiumAgent) agentManager.getOrCreateAgent(agentName);
        appiumAgent.setupDriver(driver);
        log.info("Agent {} has setup a driver", agentName);
    }

    @Then("{word} guide to app {string}")
    public void guideToApp(String agentName, String appName) {
        final String processedAppName = scenarioContext.processString(appName);
        final AppiumAgent appiumAgent = (AppiumAgent) agentManager.getOrCreateAgent(agentName);
        // AppiumDriver doesn't have a direct "get" method for apps like Selenium
        // The app is typically launched via capabilities during driver creation
        // This step is a placeholder for any additional app navigation if needed
        log.info("Agent {} guide to app {}", agentName, processedAppName);
    }

    @Then("{word} element located by {locator} should be displayed")
    public void elementShouldBeDisplayed(String agentName, By locator) {
        final AppiumAgent appiumAgent = (AppiumAgent) agentManager.getOrCreateAgent(agentName);
        WebElement element = appiumAgent.findElement(locator);
        assertTrue(element.isDisplayed(), "Element is not displayed: " + locator);
        log.info("Agent {} element {} is displayed", agentName, locator);
    }

    @Then("{word} element located by {locator} should contain text {string}")
    public void elementShouldContainText(String agentName, By locator, String expectedText) {
        final AppiumAgent appiumAgent = (AppiumAgent) agentManager.getOrCreateAgent(agentName);
        String processedText = scenarioContext.processString(expectedText);
        WebElement element = appiumAgent.findElement(locator);
        assertTrue(element.getText().contains(processedText),
                "Element text does not contain '" + processedText + "'. Actual: " + element.getText());
        log.info("Agent {} element {} contains text '{}'", agentName, locator, processedText);
    }

    @Then("{word} takes a screenshot and save as {string}")
    public void takeScreenshot(String agentName, String filename) {
        final AppiumAgent appiumAgent = (AppiumAgent) agentManager.getOrCreateAgent(agentName);
        byte[] screenshot = appiumAgent.takeScreenshot();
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

    @Then("{word} was quit")
    public void quitDriver(String agentName) {
        final AppiumAgent appiumAgent = (AppiumAgent) agentManager.getOrCreateAgent(agentName);
        appiumAgent.quitDriver();
        log.info("Agent {} was quit", agentName);
    }
}
