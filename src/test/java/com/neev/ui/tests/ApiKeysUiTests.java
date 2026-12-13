package com.neev.ui.tests;

import com.neev.api.base.TestContext;
import com.neev.api.client.ApiClient;
import com.neev.ui.base.BaseUiTest;
import com.neev.ui.pages.ApiKeysPage;
import com.neev.ui.pages.Locators;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Needs NEEV_UI_USER / NEEV_UI_PASSWORD. Every key created here is revoked again in a finally block. */
public class ApiKeysUiTests extends BaseUiTest {

    private ApiKeysPage openKeysPage() {
        return loginAsConfiguredUser().openApiKeys();
    }

    private static String uniqueName() {
        return "qa-auto-" + System.currentTimeMillis();
    }

    @Test(description = "UI-K01 API Keys page opens")
    public void apiKeysPage_opens() {
        Assert.assertTrue(openKeysPage().createButtonVisible());
    }

    @Test(description = "UI-K02 Create key shows it once and lists it")
    public void createKey_showsKey_andListsIt() {
        ApiKeysPage page = openKeysPage();
        String name = uniqueName();
        try {
            String key = page.createKey(name);
            Assert.assertTrue(key.startsWith("sk-"), "Unexpected key format");
            Assert.assertTrue(page.isListed(name), "New key not listed: " + name);
        } finally {
            cleanUp(page, name);
        }
    }

    @Test(description = "UI-K03 Empty key name cannot be created")
    public void emptyName_cannotCreateKey() {
        ApiKeysPage page = openKeysPage();
        page.startCreate().confirmCreate();
        Assert.assertFalse(page.keyIsDisplayed(4), "A key was generated without a name");
    }

    @Test(description = "UI-K04 Key created in UI works against the API")
    public void createdKey_worksAgainstApi() {
        ApiKeysPage page = openKeysPage();
        String name = uniqueName();
        try {
            String key = page.createKey(name);
            Response r = ApiClient.withAuthorization("Bearer " + key).get(ApiClient.MODELS_PATH);
            Assert.assertEquals(r.statusCode(), 200, "Fresh key rejected by API: " + r.asString());
        } finally {
            cleanUp(page, name);
        }
    }

    @Test(description = "UI-K05 Revoked key is rejected by the API")
    public void revokedKey_isRejectedByApi() throws Exception {
        ApiKeysPage page = openKeysPage();
        String name = uniqueName();
        String key = page.createKey(name);
        page.revoke(name);
        Assert.assertTrue(page.isGone(name), "Key still listed after revoke");
        int status = 0;
        for (int i = 0; i < 10; i++) {                      // revocation may take a few seconds to propagate
            status = ApiClient.withAuthorization("Bearer " + key).get(ApiClient.MODELS_PATH).statusCode();
            if (status == 401) break;
            Thread.sleep(2000);
        }
        Assert.assertEquals(status, 401, "Revoked key still accepted by the API");
    }

    private void cleanUp(ApiKeysPage page, String name) {
        try {
            if (page.isListed(name)) page.revoke(name);
        } catch (Exception ignored) {
            System.out.println("WARNING: could not clean up API key " + name + " - delete it manually");
        }
    }
}
