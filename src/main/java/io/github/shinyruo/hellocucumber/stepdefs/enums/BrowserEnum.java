package io.github.shinyruo.hellocucumber.stepdefs.enums;

import lombok.extern.log4j.Log4j2;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.safari.SafariDriver;

import java.util.Map;

@Log4j2
public enum BrowserEnum {

    CHROME("chrome") {
        @Override
        public WebDriver createDriver(Map<String, String> config) {
            ChromeOptions options = new ChromeOptions();
            if (config != null && Boolean.parseBoolean(config.getOrDefault("headless", "false"))) {
                options.addArguments("--headless=new");
            }
            if (config != null && config.containsKey("windowSize")) {
                options.addArguments("--window-size=" + config.get("windowSize"));
            }
            options.addArguments("--no-sandbox", "--disable-dev-shm-usage");
            return new ChromeDriver(options);
        }
    },
    EDGE("edge") {
        @Override
        public WebDriver createDriver(Map<String, String> config) {
            EdgeOptions options = new EdgeOptions();
            if (config != null && Boolean.parseBoolean(config.getOrDefault("headless", "false"))) {
                options.addArguments("--headless=new");
            }
            if (config != null && config.containsKey("windowSize")) {
                options.addArguments("--window-size=" + config.get("windowSize"));
            }
            return new EdgeDriver(options);
        }
    },
    FIREFOX("firefox") {
        @Override
        public WebDriver createDriver(Map<String, String> config) {
            FirefoxOptions options = new FirefoxOptions();
            if (config != null && Boolean.parseBoolean(config.getOrDefault("headless", "false"))) {
                options.addArguments("-headless");
            }
            if (config != null && config.containsKey("windowSize")) {
                String[] size = config.get("windowSize").split("x");
                options.addArguments("--width=" + size[0], "--height=" + size[1]);
            }
            return new FirefoxDriver(options);
        }
    },
    SAFARI("safari") {
        @Override
        public WebDriver createDriver(Map<String, String> config) {
            return new SafariDriver();
        }
    };

    private final String browserName;

    BrowserEnum(String browserName) {
        this.browserName = browserName;
    }

    public String getBrowserName() { return browserName; }

    public abstract WebDriver createDriver(Map<String, String> config);

    public WebDriver createDriver() { return createDriver(null); }
}
