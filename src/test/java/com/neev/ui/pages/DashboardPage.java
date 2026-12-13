package com.neev.ui.pages;

import org.openqa.selenium.WebDriver;

public class DashboardPage extends BasePage {

    public DashboardPage(WebDriver driver) {
        super(driver);
    }

    /** Logged in = login form is gone and the main navigation is visible. */
    public boolean isLoaded() {
        return isDisplayed(Locators.NAV_AI_INFERENCE, 30) && !isDisplayed(Locators.PASSWORD, 1);
    }

    public ApiKeysPage openApiKeys() {
        return new ApiKeysPage(driver).open();
    }

    public PlaygroundPage openPlayground() {
        return new PlaygroundPage(driver).open();
    }
}
