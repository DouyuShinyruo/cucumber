package io.github.shinyruo.hellocucumber.stepdefs;

import io.cucumber.java.ParameterType;
import io.github.shinyruo.hellocucumber.stepdefs.enums.BrowserEnum;
import io.restassured.http.Method;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class RegisteredParameterType {
    @ParameterType("Sunday|Monday|Tuesday|Wednesday|Thursday|Friday|Saturday")
    public String today(String today) {
        return today;
    }

    @ParameterType("chrome|edge|firefox|ie|safari")
    public WebDriver browser(String browser) {
        return BrowserEnum.valueOf(browser.toUpperCase()).createDriver();
    }

    @ParameterType("GET|POST|PUT|DELETE|PATCH|OPTIONS|HEAD|TRACE")
    public Method httpMethod(String method) {
        return Method.valueOf(method);
    }

    @ParameterType("id:[^,]+|css:[^,]+|xpath:[^,]+|name:[^,]+")
    public By locator(String locator) {
        String[] parts = locator.split(":", 2);
        String strategy = parts[0];
        String value = parts[1];
        return switch (strategy) {
            case "id" -> By.id(value);
            case "css" -> By.cssSelector(value);
            case "xpath" -> By.xpath(value);
            case "name" -> By.name(value);
            default -> throw new IllegalArgumentException("Unsupported locator strategy: " + strategy);
        };
    }
}