package com.neev.api.base;

import com.neev.api.client.ApiClient;
import com.neev.api.config.Config;
import io.restassured.response.Response;
import org.testng.SkipException;

import java.util.List;
import java.util.Map;

/** Lazily resolves shared test data (model ids) once per run. */
public final class TestContext {

    private static String chatModel;

    private TestContext() { }

    public static void requireApiKey() {
        if (Config.apiKey().isEmpty()) {
            throw new SkipException("NEEV_API_KEY is not set");
        }
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> modelEntries() {
        Response r = ApiClient.listModels();
        if (r.statusCode() != 200) {
            throw new SkipException("GET /v1/models returned " + r.statusCode() + " - cannot resolve models");
        }
        return r.jsonPath().getList("data");
    }

    @SuppressWarnings("unchecked")
    private static List<String> supportedApis(Map<String, Object> model) {
        Map<String, Object> attrs = (Map<String, Object>) model.get("attributes");
        return attrs == null ? List.of() : (List<String>) attrs.getOrDefault("supported_apis", List.of());
    }

    public static synchronized String chatModel() {
        if (chatModel != null) return chatModel;
        requireApiKey();
        if (!Config.chatModel().isEmpty()) {
            chatModel = Config.chatModel();
            return chatModel;
        }
        for (Map<String, Object> m : modelEntries()) {
            if (supportedApis(m).contains(ApiClient.CHAT_PATH)) {
                chatModel = String.valueOf(m.get("id"));
                return chatModel;
            }
        }
        throw new SkipException("No model supporting /v1/chat/completions found");
    }

    /** First model that does NOT accept the chat route, or null if every model does. */
    public static String modelWithoutChatRoute() {
        requireApiKey();
        for (Map<String, Object> m : modelEntries()) {
            if (!supportedApis(m).contains(ApiClient.CHAT_PATH)) {
                return String.valueOf(m.get("id"));
            }
        }
        return null;
    }

    /** context_window (tokens) of the chat model, or null when the catalog does not publish it. */
    public static Long chatModelContextWindow() {
        String id = chatModel();
        Response r = ApiClient.getModel(id);
        if (r.statusCode() != 200) return null;
        Number n = r.jsonPath().get("attributes.context_window");
        return n == null ? null : n.longValue();
    }
}
