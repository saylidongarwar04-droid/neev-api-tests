package com.neev.api.tests;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.neev.api.base.BaseTest;
import com.neev.api.client.ApiClient;
import com.neev.api.utils.Asserts;
import com.neev.api.utils.Payloads;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ChatCompletionFunctionalTests extends BaseTest {

    /** Sends the body; if the model rejects an optional feature (400) the test is skipped, not failed. */
    private Response sendOrSkip(Map<String, Object> body, String feature) {
        Response r = ApiClient.chat(body);
        if (r.statusCode() == 400) {
            throw new SkipException("Model '" + model() + "' does not accept " + feature + ": " + r.asString());
        }
        return r;
    }

    @Test(description = "CHAT-F01 Minimal valid request returns completion")
    public void minimalRequest_returns200_withValidSchema() {
        Response r = ApiClient.chat(Payloads.chat(model()));
        Asserts.status(r, 200);
        Assert.assertTrue(r.contentType().contains("application/json"));
        Assert.assertNotNull(r.jsonPath().get("id"), "id");
        Assert.assertEquals(r.jsonPath().getString("object"), "chat.completion");
        Assert.assertNotNull(r.jsonPath().get("created"), "created");
        Assert.assertNotNull(r.jsonPath().get("model"), "model");
        Assert.assertEquals(r.jsonPath().getList("choices").size(), 1, "default n=1");
        Assert.assertEquals(r.jsonPath().getString("choices[0].message.role"), "assistant");
        Assert.assertNotNull(r.jsonPath().get("choices[0].finish_reason"), "finish_reason");
    }

    @Test(description = "CHAT-F02 usage totals are consistent")
    public void usage_totalEqualsPromptPlusCompletion() {
        Response r = ApiClient.chat(Payloads.chat(model()));
        Asserts.status(r, 200);
        int prompt = r.jsonPath().getInt("usage.prompt_tokens");
        int completion = r.jsonPath().getInt("usage.completion_tokens");
        int total = r.jsonPath().getInt("usage.total_tokens");
        Assert.assertTrue(prompt > 0, "prompt_tokens > 0");
        Assert.assertTrue(completion > 0, "completion_tokens > 0");
        Assert.assertEquals(total, prompt + completion);
    }

    @Test(description = "CHAT-F03 System + user messages")
    public void systemAndUserMessages_returns200() {
        Map<String, Object> body = Payloads.chat(model());
        List<Object> messages = new ArrayList<>();
        messages.add(Payloads.message("system", "You are a helpful assistant."));
        messages.add(Payloads.message("user", "Say hi."));
        body.put("messages", messages);
        Asserts.status(ApiClient.chat(body), 200);
    }

    @Test(description = "CHAT-F04 Multi-turn conversation")
    public void multiTurnConversation_returns200() {
        Map<String, Object> body = Payloads.chat(model());
        List<Object> messages = new ArrayList<>();
        messages.add(Payloads.message("user", "My name is Rajat."));
        messages.add(Payloads.message("assistant", "Nice to meet you, Rajat."));
        messages.add(Payloads.message("user", "What is my name?"));
        body.put("messages", messages);
        Response r = ApiClient.chat(body);
        Asserts.status(r, 200);
        Assert.assertNotNull(r.jsonPath().get("choices[0].message"));
    }

    @Test(description = "CHAT-F05 temperature = 0")
    public void temperatureZero_returns200() {
        Map<String, Object> body = Payloads.chat(model());
        body.put("temperature", 0);
        Asserts.status(ApiClient.chat(body), 200);
    }

    @Test(description = "CHAT-F06 temperature = 2")
    public void temperatureTwo_returns200() {
        Map<String, Object> body = Payloads.chat(model());
        body.put("temperature", 2);
        Asserts.status(ApiClient.chat(body), 200);
    }

    @Test(description = "CHAT-F07 top_p accepted")
    public void topP_returns200() {
        Map<String, Object> body = Payloads.chat(model());
        body.put("top_p", 0.5);
        Asserts.status(ApiClient.chat(body), 200);
    }

    @Test(description = "CHAT-F08 n = 2 returns two choices")
    public void nTwo_returnsTwoChoices() {
        Map<String, Object> body = Payloads.chat(model());
        body.put("n", 2);
        Response r = sendOrSkip(body, "n > 1");
        Asserts.status(r, 200);
        Assert.assertEquals(r.jsonPath().getList("choices").size(), 2);
    }

    @Test(description = "CHAT-F09 max_tokens limits output")
    public void maxTokens_limitsOutput() {
        Map<String, Object> body = Payloads.chat(model(), "Write a very long story about a dragon.");
        body.put("max_tokens", 1);
        Response r = ApiClient.chat(body);
        Asserts.status(r, 200);
        Assert.assertEquals(r.jsonPath().getString("choices[0].finish_reason"), "length");
    }

    @Test(description = "CHAT-F10 max_completion_tokens takes precedence over max_tokens")
    public void maxCompletionTokens_takesPrecedence() {
        Map<String, Object> body = Payloads.chat(model(), "Count from 1 to 30 separated by spaces.");
        body.put("max_tokens", 1);
        body.put("max_completion_tokens", 60);
        Response r = sendOrSkip(body, "max_completion_tokens");
        Asserts.status(r, 200);
        Assert.assertTrue(r.jsonPath().getInt("usage.completion_tokens") > 1,
                "max_tokens=1 should have been ignored when max_completion_tokens is set");
    }

    @Test(description = "CHAT-F11 stop sequence as string")
    public void stopSequenceString_truncatesOutput() {
        Map<String, Object> body = Payloads.chat(model(), "Write the numbers 1 to 10 separated by commas, nothing else.");
        body.put("stop", ",");
        body.put("max_tokens", 100);
        Response r = ApiClient.chat(body);
        Asserts.status(r, 200);
        String content = r.jsonPath().getString("choices[0].message.content");
        Assert.assertTrue(content == null || !content.contains(","), "Output should be cut before the first comma: " + content);
    }

    @Test(description = "CHAT-F12 stop as array of 4")
    public void stopArrayOfFour_returns200() {
        Map<String, Object> body = Payloads.chat(model());
        body.put("stop", List.of("###", "@@@", "$$$", "%%%"));
        Asserts.status(ApiClient.chat(body), 200);
    }

    @Test(description = "CHAT-F14 Streaming returns SSE")
    public void stream_returnsServerSentEvents() {
        Map<String, Object> body = Payloads.chat(model());
        body.put("stream", true);
        Response r = sendOrSkip(body, "stream=true");
        Asserts.status(r, 200);
        Assert.assertTrue(r.contentType().contains("text/event-stream"), "Content-Type was " + r.contentType());
        String text = r.asString();
        Assert.assertTrue(text.contains("data:"), "No SSE 'data:' lines");
        Assert.assertTrue(text.contains("[DONE]"), "Stream did not end with [DONE]");
    }

    @Test(description = "CHAT-F15 response_format json_object")
    public void jsonObjectResponseFormat_returnsValidJson() throws Exception {
        Map<String, Object> body = Payloads.chat(model(), "Return a JSON object with one key named greeting and value hello.");
        Map<String, Object> format = new LinkedHashMap<>();
        format.put("type", "json_object");
        body.put("response_format", format);
        body.put("max_tokens", 100);
        Response r = sendOrSkip(body, "response_format=json_object");
        Asserts.status(r, 200);
        String content = r.jsonPath().getString("choices[0].message.content");
        Assert.assertNotNull(new ObjectMapper().readTree(content), "Content is not valid JSON: " + content);
    }

    @Test(description = "CHAT-F16 Tool calling")
    public void toolCall_returnsValidResponse() {
        Map<String, Object> function = new LinkedHashMap<>();
        function.put("name", "get_weather");
        function.put("description", "Get the current weather for a city");
        Map<String, Object> city = Map.of("type", "string");
        function.put("parameters", Map.of("type", "object", "properties", Map.of("city", city), "required", List.of("city")));
        Map<String, Object> tool = new LinkedHashMap<>();
        tool.put("type", "function");
        tool.put("function", function);

        Map<String, Object> body = Payloads.chat(model(), "What is the weather in Pune right now?");
        body.put("tools", List.of(tool));
        body.put("tool_choice", "auto");
        body.put("max_tokens", 100);
        Response r = sendOrSkip(body, "tools");
        Asserts.status(r, 200);
        String finish = r.jsonPath().getString("choices[0].finish_reason");
        Assert.assertTrue(finish.equals("tool_calls") || finish.equals("stop") || finish.equals("length"),
                "Unexpected finish_reason: " + finish);
        if (finish.equals("tool_calls")) {
            Assert.assertEquals(r.jsonPath().getString("choices[0].message.tool_calls[0].function.name"), "get_weather");
        }
    }

    @Test(description = "CHAT-F17 Content as array of text parts")
    public void contentPartsArray_returns200() {
        Map<String, Object> body = Payloads.chat(model());
        Map<String, Object> part = new LinkedHashMap<>();
        part.put("type", "text");
        part.put("text", "Say hello.");
        List<Object> messages = new ArrayList<>();
        messages.add(Payloads.message("user", List.of(part)));
        body.put("messages", messages);
        Asserts.status(ApiClient.chat(body), 200);
    }

    @Test(description = "CHAT-F19 reasoning_effort accepted")
    public void reasoningEffort_returns200() {
        Map<String, Object> body = Payloads.chat(model());
        body.put("reasoning_effort", "low");
        Asserts.status(ApiClient.chat(body), 200);
    }

    @Test(description = "CHAT-F20 user field accepted")
    public void userField_returns200() {
        Map<String, Object> body = Payloads.chat(model());
        body.put("user", "qa-automation");
        Asserts.status(ApiClient.chat(body), 200);
    }
}
