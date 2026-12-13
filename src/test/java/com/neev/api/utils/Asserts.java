package com.neev.api.utils;

import io.restassured.response.Response;
import org.testng.Assert;

/** Shared assertions so every test checks errors the same way. */
public final class Asserts {

    private Asserts() { }

    public static void status(Response r, int expected) {
        Assert.assertEquals(r.statusCode(), expected,
                "Unexpected status. Body: " + abbreviate(r.asString()));
    }

    /** Any 4xx (used where the docs do not specify the exact client error). */
    public static void clientError(Response r) {
        Assert.assertTrue(r.statusCode() >= 400 && r.statusCode() < 500,
                "Expected 4xx but got " + r.statusCode() + ". Body: " + abbreviate(r.asString()));
    }

    public static void noServerError(Response r) {
        Assert.assertTrue(r.statusCode() < 500,
                "Server error " + r.statusCode() + ". Body: " + abbreviate(r.asString()));
    }

    /** OpenAI error format: {"error": {"message": "...", "type": "..."}} */
    public static void openAiError(Response r) {
        Assert.assertNotNull(r.jsonPath().get("error"), "Body has no 'error' object: " + abbreviate(r.asString()));
        Assert.assertNotNull(r.jsonPath().get("error.message"), "error.message missing");
        Assert.assertNotNull(r.jsonPath().get("error.type"), "error.type missing");
    }

    public static void badRequest(Response r) {
        status(r, 400);
    }

    private static String abbreviate(String s) {
        return s == null ? "" : (s.length() > 400 ? s.substring(0, 400) + "..." : s);
    }
}
