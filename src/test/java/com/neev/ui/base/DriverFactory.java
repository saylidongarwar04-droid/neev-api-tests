package com.neev.ui.base;

import com.neev.api.config.Config;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

/** Creates Chrome. Selenium 4.6+ downloads the matching chromedriver itself (Selenium Manager). */
public final class DriverFactory {

    private DriverFactory() { }

    public static WebDriver create() {
        ChromeOptions options = new ChromeOptions();
        if (Config.headless()) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=1600,1000", "--disable-notifications", "--remote-allow-origins=*");
        return new ChromeDriver(options);
    }
}
