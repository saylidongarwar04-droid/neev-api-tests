package com.neev.api.tests;

import com.neev.api.base.BaseTest;
import com.neev.api.base.TestContext;
import com.neev.api.client.ApiClient;
import com.neev.api.utils.Asserts;
import com.neev.api.utils.Payloads;
import io.restassured.response.Response;
import org.testng.SkipException;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ChatCompletionNegativeTests extends BaseTest {

    /** Valid cheap body (max_tokens = 1) so that, if validation is missing, the call costs almost nothing. */
    private Map<String, Object> body() {
        return Payloads.cheapChat(model());
    }

    @Test(description = "CHAT-N01 Missing model")
    public void missingModel_returns400() {
        Map<String, Object> b = body();
        b.remove("model");
        Asserts.badRequest(ApiClient.chat(b));
    }

    @Test(description = "CHAT-N02 Missing messages")
    public void missingMessages_returns400() {
        Map<String, Object> b = body();
        b.remove("messages");
        Asserts.badRequest(ApiClient.chat(b));
    }

    @Test(description = "CHAT-N03 Empty messages array")
    public void emptyMessages_returns400() {
        Map<String, Object> b = body();
        b.put("messages", new ArrayList<>());
        Asserts.badRequest(ApiClient.chat(b));
    }

    @Test(description = "CHAT-N04 Invalid role")
    public void invalidRole_returns400() {
        Map<String, Object> b = body();
        b.put("messages", List.of(Payloads.message("robot", "hello")));
        Asserts.badRequest(ApiClient.chat(b));
    }

    @Test(description = "CHAT-N05 Unknown model")
    public void unknownModel_returnsClientError() {
        Asserts.clientError(ApiClient.chat(Payloads.cheapChat("no-such-model-xyz")));
    }

    @Test(description = "CHAT-N06 temperature below range")
    public void temperatureBelowZero_returns400() {
        Map<String, Object> b = body();
        b.put("temperature", -0.1);
        Asserts.badRequest(ApiClient.chat(b));
    }

    @Test(description = "CHAT-N07 temperature above range")
    public void temperatureAboveTwo_returns400() {
        Map<String, Object> b = body();
        b.put("temperature", 2.1);
        Asserts.badRequest(ApiClient.chat(b));
    }

    @Test(description = "CHAT-N08 top_p above 1")
    public void topPAboveOne_returns400() {
        Map<String, Object> b = body();
        b.put("top_p", 1.5);
        Asserts.badRequest(ApiClient.chat(b));
    }

    @Test(description = "CHAT-N09 n = 0")
    public void nZero_returns400() {
        Map<String, Object> b = body();
        b.put("n", 0);
        Asserts.badRequest(ApiClient.chat(b));
    }

    @Test(description = "CHAT-N10 n above 128")
    public void nAbove128_returns400() {
        Map<String, Object> b = body();
        b.put("n", 129);
        Asserts.badRequest(ApiClient.chat(b));
    }

    @Test(description = "CHAT-N11 More than 4 stop sequences")
    public void stopMoreThanFour_returns400() {
        Map<String, Object> b = body();
        b.put("stop", List.of("a", "b", "c", "d", "e"));
        Asserts.badRequest(ApiClient.chat(b));
    }

    @Test(description = "CHAT-N12 max_tokens = 0")
    public void maxTokensZero_returns400() {
        Map<String, Object> b = body();
        b.put("max_tokens", 0);
        Asserts.badRequest(ApiClient.chat(b));
    }

    @Test(description = "CHAT-N13 max_tokens negative")
    public void maxTokensNegative_returns400() {
        Map<String, Object> b = body();
        b.put("max_tokens", -5);
        Asserts.badRequest(ApiClient.chat(b));
    }

    @Test(description = "CHAT-N14 max_tokens wrong type")
    public void maxTokensString_returns400() {
        Map<String, Object> b = body();
        b.put("max_tokens", "ten");
        Asserts.badRequest(ApiClient.chat(b));
    }

    @Test(description = "CHAT-N15 Unsupported content part type")
    public void unsupportedContentPartType_returns400() {
        Map<String, Object> part = new LinkedHashMap<>();
        part.put("type", "video");
        part.put("text", "hello");
        Map<String, Object> b = body();
        b.put("messages", List.of(Payloads.message("user", List.of(part))));
        Asserts.badRequest(ApiClient.chat(b));
    }

    @Test(description = "CHAT-N16 Malformed JSON body")
    public void malformedJson_returns400() {
        Asserts.badRequest(ApiClient.chatRaw("{\"model\": ", "application/json"));
    }

    @Test(description = "CHAT-N17 Empty body")
    public void emptyBody_returns400() {
        Asserts.badRequest(ApiClient.authed().contentType("application/json").post(ApiClient.CHAT_PATH));
    }

    @Test(description = "CHAT-N18 Wrong Content-Type")
    public void wrongContentType_returnsClientError() {
        Asserts.clientError(ApiClient.chatRaw("model=x&messages=y", "text/plain"));
    }

    @Test(description = "CHAT-N19 GET on chat completions")
    public void getOnChatCompletions_returnsClientError() {
        Asserts.clientError(ApiClient.authed().get(ApiClient.CHAT_PATH));
    }

    @Test(description = "CHAT-N20 Unknown endpoint")
    public void unknownEndpoint_returns404() {
        Asserts.status(ApiClient.authed().get("/v1/does-not-exist"), 404);
    }

    @Test(description = "CHAT-N21 messages is not an array")
    public void messagesNotArray_returns400() {
        Map<String, Object> b = body();
        b.put("messages", "hello");
        Asserts.badRequest(ApiClient.chat(b));
    }

    @Test(description = "CHAT-N22 presence_penalty out of range")
    public void presencePenaltyOutOfRange_returns400() {
        Map<String, Object> b = body();
        b.put("presence_penalty", 3);
        Asserts.badRequest(ApiClient.chat(b));
    }

    @Test(description = "CHAT-N23 Error body follows OpenAI format")
    public void errorBody_followsOpenAiFormat() {
        Map<String, Object> b = body();
        b.remove("messages");
        Response r = ApiClient.chat(b);
        Asserts.badRequest(r);
        Asserts.openAiError(r);
    }

    @Test(description = "CHAT-N24 Model that does not support this route")
    public void modelWithoutChatRoute_returns400() {
        String other = TestContext.modelWithoutChatRoute();
        if (other == null) {
            throw new SkipException("Every listed model supports /v1/chat/completions");
        }
        Asserts.badRequest(ApiClient.chat(Payloads.cheapChat(other)));
    }
}
