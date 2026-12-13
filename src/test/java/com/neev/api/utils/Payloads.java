package com.neev.api.utils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Builders for request bodies. Keeps tests short and readable. */
public final class Payloads {

    private Payloads() { }

    public static Map<String, Object> message(String role, Object content) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("role", role);
        m.put("content", content);
        return m;
    }

    /** Smallest valid chat request: one short user message, low token limit to save credits. */
    public static Map<String, Object> chat(String model) {
        return chat(model, "Reply with the single word: hello");
    }

    public static Map<String, Object> chat(String model, String userPrompt) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", model);
        List<Object> messages = new ArrayList<>();
        messages.add(message("user", userPrompt));
        body.put("messages", messages);
        body.put("max_tokens", 64);
        return body;
    }

    /** Same as {@link #chat(String)} but with max_tokens = 1, for negative tests that should never generate. */
    public static Map<String, Object> cheapChat(String model) {
        Map<String, Object> body = chat(model);
        body.put("max_tokens", 1);
        return body;
    }

    public static Map<String, Object> speech(String model, String voice, String input) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", model);
        body.put("voice", voice);
        body.put("input", input);
        return body;
    }
}
