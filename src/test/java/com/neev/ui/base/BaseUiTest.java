package com.neev.ui.base;

import com.neev.api.config.Config;
import com.neev.ui.pages.DashboardPage;
import com.neev.ui.pages.LoginPage;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.SkipException;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** One fresh browser per test, screenshot on failure. */
public abstract class BaseUiTest {

    protected WebDriver driver;

    @BeforeMethod(alwaysRun = true)
    public void openBrowser() {
        driver = DriverFactory.create();
        driver.get(Config.consoleUrl());
    }

    @AfterMethod(alwaysRun = true)
    public void closeBrowser(ITestResult result) {
        if (driver == null) return;
        try {
            if (result.getStatus() == ITestResult.FAILURE) {
                File shot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
                Path target = Path.of("target", "screenshots", result.getName() + ".png");
                Files.createDirectories(target.getParent());
                Files.copy(shot.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (Exception ignored) {
            // a failed screenshot must never hide the real failure
        } finally {
            driver.quit();
        }
    }

    protected void requireUiCredentials() {
        if (Config.uiUser().isEmpty() || Config.uiPassword().isEmpty()) {
            throw new SkipException("Set NEEV_UI_USER and NEEV_UI_PASSWORD to run tests that need a logged-in session");
        }
    }

    /** Logs in with the configured account and returns the dashboard. */
    protected DashboardPage loginAsConfiguredUser() {
        requireUiCredentials();
        return new LoginPage(driver).loginAs(Config.uiUser(), Config.uiPassword());
    }
}
