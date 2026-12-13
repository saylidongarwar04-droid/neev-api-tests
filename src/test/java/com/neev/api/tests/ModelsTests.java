package com.neev.api.tests;

import com.neev.api.base.BaseTest;
import com.neev.api.client.ApiClient;
import com.neev.api.utils.Asserts;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ModelsTests extends BaseTest {

    private Response listResponse;
    private List<Map<String, Object>> models;

    @BeforeClass
    public void loadModels() {
        listResponse = ApiClient.listModels();
        Asserts.status(listResponse, 200);
        models = listResponse.jsonPath().getList("data");
    }

    @Test(description = "MOD-01 List models returns list object")
    public void listModels_returnsListObject() {
        Assert.assertEquals(listResponse.jsonPath().getString("object"), "list");
        Assert.assertFalse(models.isEmpty(), "data[] should not be empty");
    }

    @Test(description = "MOD-02 Each model has required fields")
    @SuppressWarnings("unchecked")
    public void eachModel_hasRequiredFields() {
        for (Map<String, Object> m : models) {
            String id = String.valueOf(m.get("id"));
            Assert.assertNotNull(m.get("id"), "id missing");
            Assert.assertEquals(m.get("object"), "model", "object for " + id);
            Assert.assertNotNull(m.get("created"), "created for " + id);
            Assert.assertNotNull(m.get("owned_by"), "owned_by for " + id);
            Map<String, Object> attrs = (Map<String, Object>) m.get("attributes");
            Assert.assertNotNull(attrs, "attributes for " + id);
            Assert.assertNotNull(attrs.get("supported_apis"), "attributes.supported_apis for " + id);
        }
    }

    @Test(description = "MOD-03 supported_apis sorted ascending")
    @SuppressWarnings("unchecked")
    public void supportedApis_areSortedAscending() {
        for (Map<String, Object> m : models) {
            Map<String, Object> attrs = (Map<String, Object>) m.get("attributes");
            if (attrs == null) continue;
            List<String> apis = (List<String>) attrs.get("supported_apis");
            List<String> sorted = new ArrayList<>(apis);
            sorted.sort(String::compareTo);
            Assert.assertEquals(apis, sorted, "supported_apis not sorted for " + m.get("id"));
        }
    }

    @Test(description = "MOD-04 context_window is positive when present")
    @SuppressWarnings("unchecked")
    public void contextWindow_whenPresent_isPositive() {
        for (Map<String, Object> m : models) {
            Map<String, Object> attrs = (Map<String, Object>) m.get("attributes");
            if (attrs == null || attrs.get("context_window") == null) continue;
            Assert.assertTrue(((Number) attrs.get("context_window")).longValue() > 0,
                    "context_window must be > 0 for " + m.get("id"));
        }
    }

    @Test(description = "MOD-05 Model ids are unique")
    public void modelIds_areUnique() {
        Set<Object> seen = new HashSet<>();
        for (Map<String, Object> m : models) {
            Assert.assertTrue(seen.add(m.get("id")), "Duplicate model id: " + m.get("id"));
        }
    }

    @Test(description = "MOD-06 Retrieve model matches list entry")
    public void retrieveModel_matchesListEntry() {
        Map<String, Object> first = models.get(0);
        Response r = ApiClient.getModel(String.valueOf(first.get("id")));
        Asserts.status(r, 200);
        Assert.assertEquals(r.jsonPath().getString("id"), String.valueOf(first.get("id")));
        Assert.assertEquals(r.jsonPath().getList("attributes.supported_apis"),
                listResponse.jsonPath().getList("data[0].attributes.supported_apis"));
    }

    @Test(description = "MOD-07 Retrieve unknown model")
    public void retrieveUnknownModel_returns404() {
        Asserts.status(ApiClient.getModel("does-not-exist-xyz"), 404);
    }

    @Test(description = "MOD-08 Retrieve model without auth")
    public void retrieveModel_withoutAuth_returns401() {
        String id = String.valueOf(models.get(0).get("id"));
        Asserts.status(ApiClient.anonymous().get(ApiClient.MODELS_PATH + "/" + id), 401);
    }

    @Test(description = "MOD-09 Content-Type is JSON")
    public void listModels_contentTypeIsJson() {
        Assert.assertTrue(listResponse.contentType().contains("application/json"),
                "Content-Type was " + listResponse.contentType());
    }

    @Test(description = "MOD-10 POST on models endpoint")
    public void postOnModels_returnsClientError() {
        Asserts.clientError(ApiClient.authed().contentType("application/json").body("{}").post(ApiClient.MODELS_PATH));
    }
}
