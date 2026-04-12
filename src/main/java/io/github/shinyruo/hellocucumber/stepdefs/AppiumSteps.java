package io.github.shinyruo.hellocucumber.stepdefs;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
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
import java.util.List;

import static org.testng.Assert.*;

@Log4j2
public class AppiumSteps extends BaseStepDefinition {

    @Given("{word} has setup a driver for {word}")
    public void setupAppiumDriver(String agentName, String platformName) {
        final AppiumAgent appiumAgent = (AppiumAgent) agentManager.getOrCreateAgent(agentName);
        log.info("Agent {} has setup a driver for platform {}", agentName, platformName);
    }

    public void setupAppiumDriver(String agentName, AppiumDriver driver) {
        final AppiumAgent appiumAgent = (AppiumAgent) agentManager.getOrCreateAgent(agentName);
        appiumAgent.setupDriver(driver);
        log.info("Agent {} has setup a driver", agentName);
    }

    // --- Element Interaction ---

    @When("{word} taps element located by {locator}")
    public void tapsElement(String agentName, By locator) {
        final AppiumAgent appiumAgent = (AppiumAgent) agentManager.getOrCreateAgent(agentName);
        WebElement element = appiumAgent.waitFor(locator, Duration.ofSeconds(10));
        element.click();
        log.info("Agent {} tapped element {}", agentName, locator);
    }

    @When("{word} enters text {string} into element located by {locator}")
    public void entersText(String agentName, String text, By locator) {
        final AppiumAgent appiumAgent = (AppiumAgent) agentManager.getOrCreateAgent(agentName);
        String processedText = scenarioContext.processString(text);
        WebElement element = appiumAgent.waitFor(locator, Duration.ofSeconds(10));
        element.clear();
        element.sendKeys(processedText);
        log.info("Agent {} entered text into element {}", agentName, locator);
    }

    @When("{word} clears text in element located by {locator}")
    public void clearsText(String agentName, By locator) {
        final AppiumAgent appiumAgent = (AppiumAgent) agentManager.getOrCreateAgent(agentName);
        WebElement element = appiumAgent.findElement(locator);
        element.clear();
        log.info("Agent {} cleared text in element {}", agentName, locator);
    }

    // --- Scroll Operations ---

    @When("{word} scrolls down")
    public void scrollDown(String agentName) {
        final AppiumAgent appiumAgent = (AppiumAgent) agentManager.getOrCreateAgent(agentName);
        appiumAgent.scrollDown();
        log.info("Agent {} scrolled down", agentName);
    }

    @When("{word} scrolls up")
    public void scrollUp(String agentName) {
        final AppiumAgent appiumAgent = (AppiumAgent) agentManager.getOrCreateAgent(agentName);
        appiumAgent.scrollUp();
        log.info("Agent {} scrolled up", agentName);
    }

    @When("{word} scrolls down to find element located by {locator}")
    public void scrollToFindElement(String agentName, By locator) {
        final AppiumAgent appiumAgent = (AppiumAgent) agentManager.getOrCreateAgent(agentName);
        appiumAgent.scrollToElement(locator, 5);
        log.info("Agent {} scrolled down to find element {}", agentName, locator);
    }

    // --- Multi-element Operations ---

    @When("{word} taps element at index {int} from elements located by {locator}")
    public void tapsElementAtIndex(String agentName, int index, By locator) {
        final AppiumAgent appiumAgent = (AppiumAgent) agentManager.getOrCreateAgent(agentName);
        List<WebElement> elements = appiumAgent.findElements(locator);
        assertTrue(index < elements.size(), "Element index " + index + " out of bounds, found " + elements.size() + " elements");
        elements.get(index).click();
        log.info("Agent {} tapped element at index {} from {}", agentName, index, locator);
    }

    // --- Keyboard ---

    @When("{word} hides keyboard")
    public void hidesKeyboard(String agentName) {
        final AppiumAgent appiumAgent = (AppiumAgent) agentManager.getOrCreateAgent(agentName);
        appiumAgent.hideKeyboard();
        log.info("Agent {} hid keyboard", agentName);
    }

    // --- Wait & Assertion ---

    @Then("{word} waits up to {int} seconds for element located by {locator} to be displayed")
    public void waitForElementDisplayed(String agentName, int seconds, By locator) {
        final AppiumAgent appiumAgent = (AppiumAgent) agentManager.getOrCreateAgent(agentName);
        WebElement element = appiumAgent.waitForDisplayed(locator, Duration.ofSeconds(seconds));
        log.info("Agent {} waited for element {} to be displayed", agentName, locator);
        scenarioContext.setContext("lastElement", element);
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

    // --- Screenshot & Cleanup ---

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
