package com.neev.api.tests;

import com.neev.api.base.BaseTest;
import com.neev.api.base.TestContext;
import com.neev.api.client.ApiClient;
import com.neev.api.utils.Asserts;
import com.neev.api.utils.Payloads;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public class ChatCompletionEdgeTests extends BaseTest {

    @Test(description = "CHAT-E01 Unicode, emoji and RTL text")
    public void unicodeAndEmojiPrompt_returns200() {
        Map<String, Object> b = Payloads.chat(model(), "नमस्ते 👋 مرحبا שלום 你好 - reply with one word.");
        Asserts.status(ApiClient.chat(b), 200);
    }

    @Test(description = "CHAT-E02 Whitespace-only content")
    public void whitespaceOnlyContent_noServerError() {
        Asserts.noServerError(ApiClient.chat(Payloads.chat(model(), "     ")));
    }

    @Test(description = "CHAT-E03 null content")
    public void nullContent_noServerError() {
        Map<String, Object> b = Payloads.cheapChat(model());
        List<Object> messages = new ArrayList<>();
        messages.add(Payloads.message("user", null));
        b.put("messages", messages);
        Asserts.noServerError(ApiClient.chat(b));
    }

    @Test(description = "CHAT-E04 Special chars / injection strings")
    public void specialCharacters_noServerError() {
        String nasty = "'; DROP TABLE users; -- <script>alert(1)</script> \" \\ \\n {{7*7}} ${jndi:ldap://x} \u0000";
        Asserts.noServerError(ApiClient.chat(Payloads.chat(model(), nasty)));
    }

    @Test(description = "CHAT-E05 Prompt larger than context window")
    public void promptExceedingContextWindow_returnsClientError() {
        Long window = TestContext.chatModelContextWindow();
        if (window == null) {
            throw new SkipException("Model does not publish context_window");
        }
        long chars = window * 5;                       // roughly 4 chars per token, so this is over the limit
        if (chars > 2_000_000L) {
            throw new SkipException("Context window too large to exceed safely (" + window + " tokens)");
        }
        String prompt = "lorem ipsum ".repeat((int) (chars / 12) + 1);
        Asserts.clientError(ApiClient.chat(withPrompt(prompt)));
    }

    private Map<String, Object> withPrompt(String prompt) {
        Map<String, Object> b = Payloads.cheapChat(model());
        List<Object> messages = new ArrayList<>();
        messages.add(Payloads.message("user", prompt));
        b.put("messages", messages);
        return b;
    }

    @Test(description = "CHAT-E07 System-only message list")
    public void systemOnlyMessage_noServerError() {
        Map<String, Object> b = Payloads.cheapChat(model());
        List<Object> messages = new ArrayList<>();
        messages.add(Payloads.message("system", "You are a helpful assistant."));
        b.put("messages", messages);
        Asserts.noServerError(ApiClient.chat(b));
    }

    @Test(description = "CHAT-E08 5 concurrent requests")
    public void concurrentRequests_noServerError() throws Exception {
        int threads = 5;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        try {
            List<Future<Integer>> futures = new ArrayList<>();
            for (int i = 0; i < threads; i++) {
                futures.add(pool.submit(() -> ApiClient.chat(Payloads.chat(model())).statusCode()));
            }
            for (Future<Integer> f : futures) {
                int status = f.get(150, TimeUnit.SECONDS);
                Assert.assertTrue(status == 200 || status == 429, "Unexpected status under concurrency: " + status);
            }
        } finally {
            pool.shutdownNow();
        }
    }

    @Test(description = "CHAT-E09 Response time within timeout")
    public void responseTime_withinTimeout() {
        Response r = ApiClient.chat(Payloads.chat(model()));
        Asserts.status(r, 200);
        long ms = r.time();
        Assert.assertTrue(ms < 120_000, "Response took " + ms + " ms (docs: timeouts are typically 60-120 s)");
    }
}
