package io.github.shinyruo.hellocucumber.agent;

import io.appium.java_client.AppiumDriver;
import lombok.Getter;
import lombok.extern.log4j.Log4j2;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.Properties;

@Getter
@Log4j2
public class AppiumAgent extends AbstractAgent {
    private AppiumDriver driver;

    protected AppiumAgent(String agentName, Properties properties) {
        super(agentName, properties);
        this.driver = null;
    }

    public void setupDriver(AppiumDriver driver) {
        this.driver = driver;
    }

    public void quitDriver() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }

    public WebElement findElement(By by) {
        return driver.findElement(by);
    }

    public List<WebElement> findElements(By by) {
        return driver.findElements(by);
    }

    public WebElement waitFor(By by, Duration timeout) {
        return new WebDriverWait(driver, timeout)
                .until(ExpectedConditions.presenceOfElementLocated(by));
    }

    public WebElement waitForDisplayed(By by, Duration timeout) {
        return new WebDriverWait(driver, timeout)
                .until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    public byte[] takeScreenshot() {
        if (driver == null) {
            log.warn("Cannot take screenshot: driver is null for agent {}", getAgentName());
            return new byte[0];
        }
        return driver.getScreenshotAs(OutputType.BYTES);
    }

    public void scrollToElement(By locator, int maxScrolls) {
        for (int i = 0; i < maxScrolls; i++) {
            List<WebElement> elements = driver.findElements(locator);
            if (!elements.isEmpty()) {
                return;
            }
            scrollDown();
        }
    }

    public void scrollDown() {
        Dimension size = driver.manage().window().getSize();
        int startX = size.width / 2;
        int startY = (int) (size.height * 0.8);
        int endY = (int) (size.height * 0.2);
        swipe(startX, startY, startX, endY, Duration.ofMillis(500));
    }

    public void scrollUp() {
        Dimension size = driver.manage().window().getSize();
        int startX = size.width / 2;
        int startY = (int) (size.height * 0.2);
        int endY = (int) (size.height * 0.8);
        swipe(startX, startY, startX, endY, Duration.ofMillis(500));
    }

    public void swipe(int startX, int startY, int endX, int endY, Duration duration) {
        new Actions(driver)
                .moveToLocation(startX, startY)
                .clickAndHold()
                .pause(duration)
                .moveToLocation(endX, endY)
                .release()
                .perform();
    }

    public void hideKeyboard() {
        try {
            driver.executeScript("mobile: hideKeyboard");
        } catch (Exception e) {
            log.debug("hideKeyboard failed for agent {}: {}", getAgentName(), e.getMessage());
        }
    }

    @Override
    public void cleanup() {
        quitDriver();
    }
}
