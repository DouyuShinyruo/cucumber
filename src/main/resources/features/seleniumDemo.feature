Feature: Selenium Agent Demo

  Demonstrates browser automation through the SeleniumAgent.

  Scenario: Basic navigation
    When MySeleniumAgent has setup a driver for chrome
    Then MySeleniumAgent guide to website "$seleniumDemoUrl"
    Then MySeleniumAgent get title of the page
    Then MySeleniumAgent was quit

  Scenario: Element interaction and assertion
    When MySeleniumAgent has setup a driver for chrome
    Then MySeleniumAgent guide to website "$seleniumDemoUrl"
    Then MySeleniumAgent enters "test@example.com" into input field located by id:name
    Then MySeleniumAgent element located by id:name should have value "test@example.com"
    Then MySeleniumAgent clicks element located by id:submit
    Then MySeleniumAgent element located by id:message should be displayed
    Then MySeleniumAgent element located by id:message should contain text "Received"
    Then MySeleniumAgent was quit

  Scenario: Wait and screenshot
    When MySeleniumAgent has setup a driver for chrome
    Then MySeleniumAgent guide to website "$seleniumDemoUrl"
    Then MySeleniumAgent waits for element located by id:submit within 10 seconds
    Then MySeleniumAgent takes a screenshot and save as "selenium-page.png"
    Then MySeleniumAgent was quit

  Scenario: Dropdown selection
    When MySeleniumAgent has setup a driver for chrome
    Then MySeleniumAgent guide to website "$seleniumDemoUrl"
    Then MySeleniumAgent selects "1-3" from dropdown located by id:select-element
    Then MySeleniumAgent was quit

  Scenario: Scroll to element
    When MySeleniumAgent has setup a driver for chrome
    Then MySeleniumAgent guide to website "$seleniumDemoUrl"
    Then MySeleniumAgent scrolls to element located by id:submit
    Then MySeleniumAgent was quit
