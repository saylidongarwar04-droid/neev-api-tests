package com.neev.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ApiKeysPage extends BasePage {

    private static final Pattern KEY = Pattern.compile("sk-[A-Za-z0-9_\\-]+");

    public ApiKeysPage(WebDriver driver) {
        super(driver);
    }

    /** Navigates AI Inference > Security > API Keys (menus that are already open are skipped). */
    public ApiKeysPage open() {
        clickIfPresent(Locators.NAV_AI_INFERENCE, 5);
        clickIfPresent(Locators.NAV_SECURITY, 5);
        click(Locators.NAV_API_KEYS);
        visible(Locators.CREATE_KEY_BUTTON);
        return this;
    }

    public boolean createButtonVisible() {
        return isDisplayed(Locators.CREATE_KEY_BUTTON, 10);
    }

    public ApiKeysPage startCreate() {
        click(Locators.CREATE_KEY_BUTTON);
        return this;
    }

    public ApiKeysPage enterName(String name) {
        By input = isDisplayed(Locators.KEY_NAME_INPUT, 5) ? Locators.KEY_NAME_INPUT : Locators.KEY_NAME_INPUT_FALLBACK;
        type(input, name);
        return this;
    }

    public ApiKeysPage confirmCreate() {
        click(Locators.KEY_CONFIRM_CREATE);
        return this;
    }

    public boolean keyIsDisplayed(int seconds) {
        return isDisplayed(Locators.KEY_VALUE, seconds);
    }

    /** Reads the one-time key from the dialog. The docs say it is shown only once. */
    public String readKey() {
        WebElement element = visible(Locators.KEY_VALUE);
        String raw = element.getText();
        if (raw == null || raw.isBlank()) raw = element.getAttribute("value");
        Matcher m = KEY.matcher(raw == null ? "" : raw);
        if (!m.find()) throw new AssertionError("No API key found in: " + raw);
        return m.group();
    }

    public ApiKeysPage closeKeyDialog() {
        if (!clickIfPresent(Locators.KEY_DIALOG_CLOSE, 3)) {
            driver.switchTo().activeElement().sendKeys(Keys.ESCAPE);
        }
        return this;
    }

    /** Full flow: open dialog, type name, create, read key, close dialog. */
    public String createKey(String name) {
        startCreate().enterName(name).confirmCreate();
        String key = readKey();
        closeKeyDialog();
        return key;
    }

    public boolean isListed(String name) {
        return isDisplayed(Locators.keyRow(name), 10);
    }

    public ApiKeysPage revoke(String name) {
        click(Locators.keyRowAction(name));
        click(Locators.KEY_CONFIRM_REVOKE);
        return this;
    }

    public boolean isGone(String name) {
        return disappears(Locators.keyRow(name), 15);
    }
}
