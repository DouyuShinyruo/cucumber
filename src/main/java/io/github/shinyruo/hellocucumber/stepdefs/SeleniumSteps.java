package io.github.shinyruo.hellocucumber.stepdefs;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.github.shinyruo.hellocucumber.agent.selenium.SeleniumAgent;
import io.github.shinyruo.hellocucumber.stepdefs.common.BaseStepDefinition;
import lombok.extern.log4j.Log4j2;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Set;

import static org.testng.Assert.*;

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

    // --- Element Interaction ---

    @When("{word} enters {string} into input field located by {locator}")
    public void entersTextIntoField(String agentName, String text, By locator) {
        final SeleniumAgent seleniumAgent = (SeleniumAgent) agentManager.getOrCreateAgent(agentName);
        String processedText = scenarioContext.processString(text);
        WebElement element = seleniumAgent.waitFor(locator, Duration.ofSeconds(10));
        element.clear();
        element.sendKeys(processedText);
        log.info("Agent {} entered text into {}", agentName, locator);
    }

    @When("{word} clicks element located by {locator}")
    public void clicksElement(String agentName, By locator) {
        final SeleniumAgent seleniumAgent = (SeleniumAgent) agentManager.getOrCreateAgent(agentName);
        WebElement element = seleniumAgent.waitFor(locator, Duration.ofSeconds(10));
        element.click();
        log.info("Agent {} clicked element {}", agentName, locator);
    }

    @When("{word} clears input field located by {locator}")
    public void clearsInputField(String agentName, By locator) {
        final SeleniumAgent seleniumAgent = (SeleniumAgent) agentManager.getOrCreateAgent(agentName);
        WebElement element = seleniumAgent.findElement(locator);
        element.clear();
        log.info("Agent {} cleared input field {}", agentName, locator);
    }

    @When("{word} hovers over element located by {locator}")
    public void hoversOverElement(String agentName, By locator) {
        final SeleniumAgent seleniumAgent = (SeleniumAgent) agentManager.getOrCreateAgent(agentName);
        WebDriver driver = seleniumAgent.getDriver();
        WebElement element = seleniumAgent.findElement(locator);
        new Actions(driver).moveToElement(element).perform();
        log.info("Agent {} hovered over element {}", agentName, locator);
    }

    @When("{word} scrolls to element located by {locator}")
    public void scrollToElement(String agentName, By locator) {
        final SeleniumAgent seleniumAgent = (SeleniumAgent) agentManager.getOrCreateAgent(agentName);
        WebDriver driver = seleniumAgent.getDriver();
        WebElement element = seleniumAgent.findElement(locator);
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", element);
        log.info("Agent {} scrolled to element {}", agentName, locator);
    }

    // --- Alert Operations ---

    @Then("{word} should see alert containing text {string}")
    public void shouldSeeAlertContaining(String agentName, String expectedText) {
        final SeleniumAgent seleniumAgent = (SeleniumAgent) agentManager.getOrCreateAgent(agentName);
        WebDriver driver = seleniumAgent.getDriver();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        String actualText = alert.getText();
        assertTrue(actualText.contains(expectedText),
                "Alert text does not contain '" + expectedText + "'. Actual: " + actualText);
        log.info("Agent {} saw alert containing '{}'", agentName, expectedText);
    }

    @When("{word} accepts the alert")
    public void acceptsAlert(String agentName) {
        final SeleniumAgent seleniumAgent = (SeleniumAgent) agentManager.getOrCreateAgent(agentName);
        seleniumAgent.getDriver().switchTo().alert().accept();
        log.info("Agent {} accepted the alert", agentName);
    }

    @When("{word} dismisses the alert")
    public void dismissesAlert(String agentName) {
        final SeleniumAgent seleniumAgent = (SeleniumAgent) agentManager.getOrCreateAgent(agentName);
        seleniumAgent.getDriver().switchTo().alert().dismiss();
        log.info("Agent {} dismissed the alert", agentName);
    }

    // --- iFrame Operations ---

    @When("{word} switches to iframe located by {locator}")
    public void switchesToIframe(String agentName, By locator) {
        final SeleniumAgent seleniumAgent = (SeleniumAgent) agentManager.getOrCreateAgent(agentName);
        WebDriver driver = seleniumAgent.getDriver();
        WebElement iframe = seleniumAgent.findElement(locator);
        driver.switchTo().frame(iframe);
        log.info("Agent {} switched to iframe {}", agentName, locator);
    }

    @When("{word} switches to default content")
    public void switchesToDefaultContent(String agentName) {
        final SeleniumAgent seleniumAgent = (SeleniumAgent) agentManager.getOrCreateAgent(agentName);
        seleniumAgent.getDriver().switchTo().defaultContent();
        log.info("Agent {} switched to default content", agentName);
    }

    // --- Dropdown Operations ---

    @When("{word} selects {string} from dropdown located by {locator}")
    public void selectsFromDropdown(String agentName, String optionText, By locator) {
        final SeleniumAgent seleniumAgent = (SeleniumAgent) agentManager.getOrCreateAgent(agentName);
        WebElement element = seleniumAgent.findElement(locator);
        Select select = new Select(element);
        select.selectByVisibleText(optionText);
        log.info("Agent {} selected '{}' from dropdown {}", agentName, optionText, locator);
    }

    // --- Window Operations ---

    @When("{word} switches to new window")
    public void switchesToNewWindow(String agentName) {
        final SeleniumAgent seleniumAgent = (SeleniumAgent) agentManager.getOrCreateAgent(agentName);
        WebDriver driver = seleniumAgent.getDriver();
        String currentWindow = driver.getWindowHandle();
        Set<String> allWindows = driver.getWindowHandles();
        allWindows.remove(currentWindow);
        assertFalse(allWindows.isEmpty(), "No new window found");
        scenarioContext.setContext("originalWindow", currentWindow);
        driver.switchTo().window(allWindows.iterator().next());
        log.info("Agent {} switched to new window", agentName);
    }

    @When("{word} switches to original window")
    public void switchesToOriginalWindow(String agentName) {
        final SeleniumAgent seleniumAgent = (SeleniumAgent) agentManager.getOrCreateAgent(agentName);
        String originalWindow = (String) scenarioContext.getContext("originalWindow");
        assertNotNull(originalWindow, "No original window stored. Use 'switches to new window' first.");
        seleniumAgent.getDriver().switchTo().window(originalWindow);
        log.info("Agent {} switched back to original window", agentName);
    }

    // --- Wait & Assertion ---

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

    @Then("{word} element located by {locator} should have value {string}")
    public void elementShouldHaveValue(String agentName, By locator, String expectedValue) {
        final SeleniumAgent seleniumAgent = (SeleniumAgent) agentManager.getOrCreateAgent(agentName);
        String processedValue = scenarioContext.processString(expectedValue);
        WebElement element = seleniumAgent.findElement(locator);
        String actualValue = element.getDomProperty("value");
        assertEquals(actualValue, processedValue,
                "Element value expected '" + processedValue + "' but was '" + actualValue + "'");
        log.info("Agent {} element {} has value '{}'", agentName, locator, processedValue);
    }

    // --- Cookie Operations ---

    @Then("{word} should have cookie named {string}")
    public void shouldHaveCookie(String agentName, String cookieName) {
        final SeleniumAgent seleniumAgent = (SeleniumAgent) agentManager.getOrCreateAgent(agentName);
        Cookie cookie = seleniumAgent.getDriver().manage().getCookieNamed(cookieName);
        assertNotNull(cookie, "Cookie '" + cookieName + "' not found");
        log.info("Agent {} has cookie '{}'", agentName, cookieName);
    }

    @When("{word} adds cookie {string} with value {string}")
    public void addCookie(String agentName, String name, String value) {
        final SeleniumAgent seleniumAgent = (SeleniumAgent) agentManager.getOrCreateAgent(agentName);
        Cookie cookie = new Cookie.Builder(name, value).build();
        seleniumAgent.getDriver().manage().addCookie(cookie);
        log.info("Agent {} added cookie '{}'", agentName, name);
    }

    @When("{word} deletes cookie named {string}")
    public void deleteCookie(String agentName, String cookieName) {
        final SeleniumAgent seleniumAgent = (SeleniumAgent) agentManager.getOrCreateAgent(agentName);
        seleniumAgent.getDriver().manage().deleteCookieNamed(cookieName);
        log.info("Agent {} deleted cookie '{}'", agentName, cookieName);
    }
}
