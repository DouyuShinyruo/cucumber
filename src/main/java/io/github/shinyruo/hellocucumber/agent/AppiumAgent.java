package io.github.shinyruo.hellocucumber.agent;

import io.appium.java_client.AppiumDriver;
import lombok.Getter;
import lombok.extern.log4j.Log4j2;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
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

    public WebElement waitFor(By by, Duration timeout) {
        return new WebDriverWait(driver, timeout)
                .until(ExpectedConditions.presenceOfElementLocated(by));
    }

    public byte[] takeScreenshot() {
        if (driver == null) {
            log.warn("Cannot take screenshot: driver is null for agent {}", getAgentName());
            return new byte[0];
        }
        return driver.getScreenshotAs(OutputType.BYTES);
    }

    @Override
    public void cleanup() {
        quitDriver();
    }
}
