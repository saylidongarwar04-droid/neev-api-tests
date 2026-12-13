package com.neev.ui.pages;

import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public boolean isShown() {
        return isDisplayed(Locators.PASSWORD, 20);
    }

    public String passwordFieldType() {
        return visible(Locators.PASSWORD).getAttribute("type");
    }

    public LoginPage submitWith(String email, String password) {
        if (!email.isEmpty()) type(Locators.EMAIL, email);
        if (!password.isEmpty()) type(Locators.PASSWORD, password);
        click(Locators.LOGIN_SUBMIT);
        return this;
    }

    public boolean errorIsShown() {
        return isDisplayed(Locators.LOGIN_ERROR, 8);
    }

    public DashboardPage loginAs(String email, String password) {
        submitWith(email, password);
        DashboardPage dashboard = new DashboardPage(driver);
        if (!dashboard.isLoaded()) {
            throw new AssertionError("Dashboard did not load after login (check credentials, 2FA/captcha, or locators)");
        }
        return dashboard;
    }
}
