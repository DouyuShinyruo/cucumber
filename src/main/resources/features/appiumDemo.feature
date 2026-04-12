Feature: An example for Appium mobile automation

  Scenario: The example for Appium on Android
    When MyAppiumAgent has setup a driver for android
    Then MyAppiumAgent guide to app "com.example.app"
    Then MyAppiumAgent element located by id:welcome_button should be displayed
    Then MyAppiumAgent element located by id:welcome_text should contain text "Welcome"
    Then MyAppiumAgent takes a screenshot and save as "android_welcome.png"
    Then MyAppiumAgent was quit

  Scenario: The example for Appium on iOS
    When MyAppiumAgent has setup a driver for ios
    Then MyAppiumAgent guide to app "com.example.app"
    Then MyAppiumAgent element located by xpath://XCUIElementTypeButton[@name='Login'] should be displayed
    Then MyAppiumAgent takes a screenshot and save as "ios_login.png"
    Then MyAppiumAgent was quit
