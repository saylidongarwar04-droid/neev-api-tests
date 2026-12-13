package com.neev.ui.tests;

import com.neev.ui.base.BaseUiTest;
import com.neev.ui.pages.PlaygroundPage;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Needs NEEV_UI_USER / NEEV_UI_PASSWORD. P02 sends one tiny prompt, so it uses a few tokens. */
public class PlaygroundUiTests extends BaseUiTest {

    private PlaygroundPage openPlayground() {
        return loginAsConfiguredUser().openPlayground();
    }

    @Test(description = "UI-P01 Playground shows configuration panel and prompt editor")
    public void playground_showsConfigAndPromptAreas() {
        PlaygroundPage page = openPlayground();
        Assert.assertTrue(page.configPanelVisible(), "Configuration panel (Temperature) not visible");
        Assert.assertTrue(page.promptEditorVisible(), "Prompt editor not visible");
    }

    @Test(description = "UI-P02 Sending a prompt shows output metrics")
    public void sendPrompt_showsMetrics() {
        PlaygroundPage page = openPlayground();
        page.enterPrompt("Reply with the single word: hello").run();
        Assert.assertTrue(page.metricsVisible(90), "No token count / TTFT metrics after running the prompt");
    }

    @Test(description = "UI-P03 Empty prompt does not run")
    public void emptyPrompt_doesNotShowMetrics() {
        PlaygroundPage page = openPlayground();
        page.run();
        Assert.assertFalse(page.metricsVisible(4), "Metrics shown although no prompt was entered");
    }
}
