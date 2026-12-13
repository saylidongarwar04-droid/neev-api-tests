package com.neev.ui.pages;

import org.openqa.selenium.By;

/**
 * ALL locators live here. They are based on visible text, input types and ARIA roles because the console's HTML
 * was not available when this was written. If a locator fails on the first run, fix it in this one file
 * (Chrome DevTools: right-click the element > Inspect).
 */
public final class Locators {

    private Locators() { }

    // ---------- generic ----------
    public static By clickable(String text) {
        return By.xpath("//*[self::a or self::button or @role='button' or @role='menuitem' or @role='tab' or @role='link']"
                + "[contains(normalize-space(.),'" + text + "')]");
    }

    public static By anyText(String text) {
        return By.xpath("//*[contains(normalize-space(text()),'" + text + "')]");
    }

    private static final String DIALOG = "(@role='dialog' or @role='alertdialog' or contains(@class,'modal') or contains(@class,'Modal'))";

    // ---------- login ----------
    public static final By EMAIL = By.cssSelector(
            "input[type='email'], input[name='email'], input[name='username'], input[placeholder*='mail' i]");
    public static final By PASSWORD = By.cssSelector("input[type='password']");
    public static final By LOGIN_SUBMIT = By.xpath("//button[@type='submit' or contains(normalize-space(.),'Log in') "
            + "or contains(normalize-space(.),'Login') or contains(normalize-space(.),'Sign in')]");
    public static final By LOGIN_ERROR = By.cssSelector("[role='alert'], [class*='error' i], [class*='toast' i], [class*='invalid' i]");

    // ---------- navigation (labels taken from the docs: AI Inference > Security > API Keys) ----------
    public static final By NAV_AI_INFERENCE = clickable("AI Inference");
    public static final By NAV_SECURITY = clickable("Security");
    public static final By NAV_API_KEYS = clickable("API Keys");
    public static final By NAV_PLAYGROUND = clickable("Playground");

    // ---------- API keys ----------
    public static final By CREATE_KEY_BUTTON = clickable("Create New API Key");
    public static final By KEY_NAME_INPUT = By.xpath("(//*[" + DIALOG + "]//input[not(@type='hidden') and not(@type='password')])[1]");
    public static final By KEY_NAME_INPUT_FALLBACK = By.xpath("(//input[@type='text'])[last()]");
    public static final By KEY_CONFIRM_CREATE = By.xpath("(//*[" + DIALOG + "]//button[contains(normalize-space(.),'Create') "
            + "or contains(normalize-space(.),'Generate') or contains(normalize-space(.),'Save')])[last()]");
    public static final By KEY_VALUE = By.xpath("//*[contains(text(),'sk-')] | //input[starts-with(@value,'sk-')]");
    public static final By KEY_DIALOG_CLOSE = By.xpath("(//*[" + DIALOG + "]//button[contains(normalize-space(.),'Done') "
            + "or contains(normalize-space(.),'Close') or contains(normalize-space(.),'Got it') or contains(normalize-space(.),'OK')])[last()]");

    public static By keyRow(String name) {
        return By.xpath("//*[self::tr or @role='row' or self::li][contains(normalize-space(.),'" + name + "')]");
    }

    public static By keyRowAction(String name) {
        return By.xpath("//*[self::tr or @role='row' or self::li][contains(normalize-space(.),'" + name + "')]"
                + "//button[contains(normalize-space(.),'Revoke') or contains(normalize-space(.),'Delete') "
                + "or contains(@aria-label,'Revoke') or contains(@aria-label,'Delete') or contains(@aria-label,'delete')]");
    }

    public static final By KEY_CONFIRM_REVOKE = By.xpath("(//*[" + DIALOG + "]//button[contains(normalize-space(.),'Revoke') "
            + "or contains(normalize-space(.),'Delete') or contains(normalize-space(.),'Confirm') or contains(normalize-space(.),'Yes')])[last()]");

    // ---------- playground ----------
    public static final By PLAYGROUND_PROMPT = By.cssSelector("textarea");
    public static final By PLAYGROUND_RUN = By.xpath("//button[contains(normalize-space(.),'Run') or contains(normalize-space(.),'Send') "
            + "or contains(normalize-space(.),'Generate') or contains(normalize-space(.),'Submit')]");
    public static final By PLAYGROUND_TEMPERATURE = anyText("Temperature");
    public static final By PLAYGROUND_METRICS = By.xpath("//*[contains(normalize-space(text()),'TTFT') "
            + "or contains(normalize-space(text()),'Time to first token') or contains(normalize-space(text()),'Tokens')]");
}
