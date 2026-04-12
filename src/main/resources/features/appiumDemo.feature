Feature: Appium Agent Demo

  Demonstrates mobile automation through the AppiumAgent.

  Scenario: Basic element interaction on Android
    When MyAppiumAgent has setup a driver for android
    Then MyAppiumAgent waits up to 10 seconds for element located by id:welcome_button to be displayed
    When MyAppiumAgent taps element located by id:welcome_button
    Then MyAppiumAgent was quit

  Scenario: Text input and keyboard
    When MyAppiumAgent has setup a driver for android
    Then MyAppiumAgent waits up to 10 seconds for element located by id:email_field to be displayed
    When MyAppiumAgent enters text "user@example.com" into element located by id:email_field
    When MyAppiumAgent hides keyboard
    Then MyAppiumAgent takes a screenshot and save as "appium-input.png"
    Then MyAppiumAgent was quit

  Scenario: Scroll to find element
    When MyAppiumAgent has setup a driver for android
    Then MyAppiumAgent scrolls down to find element located by id:footer_link
    Then MyAppiumAgent element located by id:footer_link should be displayed
    Then MyAppiumAgent was quit

  Scenario: Multi-element selection by index
    When MyAppiumAgent has setup a driver for android
    Then MyAppiumAgent taps element at index 0 from elements located by id:menu_item
    Then MyAppiumAgent was quit
