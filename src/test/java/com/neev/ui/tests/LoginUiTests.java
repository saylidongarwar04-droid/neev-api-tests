package com.neev.ui.tests;

import com.neev.api.config.Config;
import com.neev.ui.base.BaseUiTest;
import com.neev.ui.pages.DashboardPage;
import com.neev.ui.pages.LoginPage;
import com.neev.ui.pages.Locators;
import org.testng.Assert;
import org.testng.annotations.Test;

public class LoginUiTests extends BaseUiTest {

    @Test(description = "UI-L01 Login page loads")
    public void loginPage_loads() {
        Assert.assertTrue(driver.getTitle().contains("Neev"), "Title was: " + driver.getTitle());
        Assert.assertTrue(new LoginPage(driver).isShown(), "Login form (password field) not shown to an anonymous visitor");
    }

    @Test(description = "UI-L02 Password field is masked")
    public void passwordField_isMasked() {
        Assert.assertEquals(new LoginPage(driver).passwordFieldType(), "password");
    }

    @Test(description = "UI-L03 Empty credentials are not accepted")
    public void emptyCredentials_stayOnLoginPage() {
        LoginPage login = new LoginPage(driver);
        Assert.assertTrue(login.isShown());
        login.submitWith("", "");
        Assert.assertTrue(login.isShown(), "Login form disappeared after submitting empty credentials");
        Assert.assertFalse(login.isDisplayed(Locators.NAV_AI_INFERENCE, 3), "Dashboard menu visible without logging in");
    }

    @Test(description = "UI-L04 Invalid credentials are rejected")
    public void invalidCredentials_areRejected() {
        LoginPage login = new LoginPage(driver);
        Assert.assertTrue(login.isShown());
        login.submitWith("no.such.user." + System.currentTimeMillis() + "@example.com", "Wrong#Pass123");
        Assert.assertTrue(login.errorIsShown() || login.isShown(), "Neither an error nor the login form is visible");
        Assert.assertFalse(login.isDisplayed(Locators.NAV_AI_INFERENCE, 3), "Dashboard menu visible after invalid login");
    }

    @Test(description = "UI-L05 Valid login reaches the dashboard")
    public void validLogin_reachesDashboard() {
        DashboardPage dashboard = loginAsConfiguredUser();
        Assert.assertTrue(dashboard.isLoaded());
        Assert.assertTrue(driver.getCurrentUrl().startsWith(Config.consoleUrl()), "Left the console domain: " + driver.getCurrentUrl());
    }
}
