package com.neev.api.client;

import com.neev.api.config.Config;
import io.restassured.RestAssured;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.LogConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Map;

import static io.restassured.RestAssured.given;

/** Thin wrapper over REST Assured. Tests never build raw requests themselves. */
public final class ApiClient {

    public static final String CHAT_PATH = "/v1/chat/completions";
    public static final String MODELS_PATH = "/v1/models";
    public static final String SPEECH_PATH = "/v1/audio/speech";

    static {
        RestAssured.config = RestAssuredConfig.config()
                .logConfig(LogConfig.logConfig()
                        .blacklistHeader("Authorization")   // never print the key
                        .enableLoggingOfRequestAndResponseIfValidationFails())
                .httpClient(HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", 15_000)
                        .setParam("http.socket.timeout", 130_000));
    }

    private ApiClient() { }

    private static RequestSpecification base() {
        return given().baseUri(Config.baseUrl());
    }

    /** Request with the real API key. */
    public static RequestSpecification authed() {
        RequestSpecification spec = withAuthorization("Bearer " + Config.apiKey());
        if (!Config.orgId().isEmpty())     spec.header("OrgID", Config.orgId());
        if (!Config.projectId().isEmpty()) spec.header("ProjectID", Config.projectId());
        return spec;
    }

    /** Request with an arbitrary Authorization header value (used by auth tests). */
    public static RequestSpecification withAuthorization(String headerValue) {
        return base().header("Authorization", headerValue);
    }

    /** Request with no Authorization header at all. */
    public static RequestSpecification anonymous() {
        return base();
    }

    // ---- convenience calls -------------------------------------------------

    public static Response chat(Map<String, Object> body) {
        return authed().contentType(ContentType.JSON).body(body).post(CHAT_PATH);
    }

    public static Response chatRaw(String rawBody, String contentType) {
        return authed().contentType(contentType).body(rawBody).post(CHAT_PATH);
    }

    public static Response listModels() {
        return authed().get(MODELS_PATH);
    }

    public static Response getModel(String id) {
        return authed().get(MODELS_PATH + "/" + id);
    }

    public static Response speech(Map<String, Object> body) {
        return authed().contentType(ContentType.JSON).body(body).post(SPEECH_PATH);
    }
}
