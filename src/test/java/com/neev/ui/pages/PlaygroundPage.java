package com.neev.ui.pages;

import org.openqa.selenium.WebDriver;

public class PlaygroundPage extends BasePage {

    public PlaygroundPage(WebDriver driver) {
        super(driver);
    }

    public PlaygroundPage open() {
        clickIfPresent(Locators.NAV_AI_INFERENCE, 5);
        click(Locators.NAV_PLAYGROUND);
        visible(Locators.PLAYGROUND_PROMPT);
        return this;
    }

    public boolean configPanelVisible() {
        return isDisplayed(Locators.PLAYGROUND_TEMPERATURE, 10);
    }

    public boolean promptEditorVisible() {
        return isDisplayed(Locators.PLAYGROUND_PROMPT, 10);
    }

    public PlaygroundPage enterPrompt(String prompt) {
        type(Locators.PLAYGROUND_PROMPT, prompt);
        return this;
    }

    public PlaygroundPage run() {
        click(Locators.PLAYGROUND_RUN);
        return this;
    }

    /** Docs: the output panel shows token count and time-to-first-token (TTFT) after a run. */
    public boolean metricsVisible(int seconds) {
        return isDisplayed(Locators.PLAYGROUND_METRICS, seconds);
    }
}
