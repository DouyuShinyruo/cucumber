package io.github.shinyruo.hellocucumber.stepdefs;

import org.openqa.selenium.By;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class RegisteredParameterTypeTest {

    private RegisteredParameterType parameterType;

    @BeforeMethod
    public void setUp() {
        parameterType = new RegisteredParameterType();
    }

    @Test
    public void testLocatorId() {
        By locator = parameterType.locator("id:myElement");
        assertNotNull(locator, "Locator should not be null");
        assertEquals(locator.toString(), "By.id: myElement");
    }

    @Test
    public void testLocatorCss() {
        By locator = parameterType.locator("css:.my-class");
        assertNotNull(locator, "Locator should not be null");
        assertEquals(locator.toString(), "By.cssSelector: .my-class");
    }

    @Test
    public void testLocatorXpath() {
        By locator = parameterType.locator("xpath://div[@class='test']");
        assertNotNull(locator, "Locator should not be null");
        assertEquals(locator.toString(), "By.xpath: //div[@class='test']");
    }

    @Test
    public void testLocatorName() {
        By locator = parameterType.locator("name:username");
        assertNotNull(locator, "Locator should not be null");
        assertEquals(locator.toString(), "By.name: username");
    }

    @Test(expectedExceptions = IllegalArgumentException.class)
    public void testLocatorInvalid() {
        // Test unsupported locator strategy
        parameterType.locator("invalid:someValue");
    }

    @Test
    public void testLocatorWithComplexId() {
        By locator = parameterType.locator("id:complex-id_123");
        assertNotNull(locator, "Locator should not be null");
        assertTrue(locator.toString().contains("complex-id_123"));
    }

    @Test
    public void testLocatorWithComplexCss() {
        By locator = parameterType.locator("css:div.container > p#special");
        assertNotNull(locator, "Locator should not be null");
        assertTrue(locator.toString().contains("div.container > p#special"));
    }

    @Test
    public void testLocatorWithComplexXpath() {
        By locator = parameterType.locator("xpath://body/div[1]/form[@action='submit']");
        assertNotNull(locator, "Locator should not be null");
        assertTrue(locator.toString().contains("//body/div[1]/form[@action='submit']"));
    }

    @Test
    public void testToday() {
        // Test the today parameter type
        String result = parameterType.today("Monday");
        assertEquals(result, "Monday");
    }

    @Test(enabled = false)
    public void testBrowser() {
        // Note: This test is disabled because it creates actual WebDriver instances
        // which requires browser drivers to be installed
        // In a real test environment, you might want to mock this or use Selenium Grid
        try {
            parameterType.browser("chrome");
            fail("Should have thrown exception or successfully created driver");
        } catch (Exception e) {
            // Expected if ChromeDriver is not installed
            assertTrue(e.getMessage().contains("chromedriver") || e.getMessage().contains("Chrome"));
        }
    }
}
