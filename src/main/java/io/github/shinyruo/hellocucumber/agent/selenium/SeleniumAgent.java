package io.github.shinyruo.hellocucumber.agent.selenium;

import io.github.shinyruo.hellocucumber.agent.AbstractAgent;
import lombok.Getter;
import lombok.extern.log4j.Log4j2;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.Properties;

@Getter
@Log4j2
public class SeleniumAgent extends AbstractAgent {
    private WebDriver driver;

    public SeleniumAgent(String agentName, Properties properties) {
        super(agentName, properties);
        this.driver = null;
    }

    public void setupDriver(WebDriver driver) {
        this.driver = driver;
    }

    public void quitDriver() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }

    public WebElement findElement(By by) {
        return new DelegatingWebElement(driver.findElement(by));
    }

    public WebElement waitFor(By by, Duration timeout) {
        return new WebDriverWait(driver, timeout)
                .until(ExpectedConditions.presenceOfElementLocated(by));
    }

    public byte[] takeScreenshot() {
        if (driver == null) {
            log.warn("Cannot take screenshot: driver is null for agent {}", getAgentName());
            return new byte[0];
        }
        return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
    }

    @Override
    public void cleanup() {
        quitDriver();
    }
}
