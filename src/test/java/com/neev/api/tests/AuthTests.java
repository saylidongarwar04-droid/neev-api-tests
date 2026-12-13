package com.neev.api.tests;

import com.neev.api.base.TestContext;
import com.neev.api.client.ApiClient;
import com.neev.api.config.Config;
import com.neev.api.utils.Asserts;
import com.neev.api.utils.Payloads;
import io.restassured.response.Response;
import org.testng.annotations.Test;

public class AuthTests {

    private static final String BAD_KEY = "Bearer sk-nc-this-key-does-not-exist-0000000000";

    @Test(description = "AUTH-01 Valid API key is accepted")
    public void validApiKey_returns200() {
        TestContext.requireApiKey();
        Asserts.status(ApiClient.listModels(), 200);
    }

    @Test(description = "AUTH-02 Missing Authorization header")
    public void missingAuthorizationHeader_returns401() {
        Asserts.status(ApiClient.anonymous().get(ApiClient.MODELS_PATH), 401);
    }

    @Test(description = "AUTH-03 Invalid API key")
    public void invalidApiKey_returns401() {
        Asserts.status(ApiClient.withAuthorization(BAD_KEY).get(ApiClient.MODELS_PATH), 401);
    }

    @Test(description = "AUTH-04 Empty bearer token")
    public void emptyBearerToken_returns401() {
        Asserts.status(ApiClient.withAuthorization("Bearer ").get(ApiClient.MODELS_PATH), 401);
    }

    @Test(description = "AUTH-05 Wrong auth scheme")
    public void wrongAuthScheme_returns401() {
        TestContext.requireApiKey();
        Asserts.status(ApiClient.withAuthorization("Basic " + Config.apiKey()).get(ApiClient.MODELS_PATH), 401);
    }

    @Test(description = "AUTH-06 Key sent without Bearer prefix")
    public void tokenWithoutBearerPrefix_returns401() {
        TestContext.requireApiKey();
        Asserts.status(ApiClient.withAuthorization(Config.apiKey()).get(ApiClient.MODELS_PATH), 401);
    }

    @Test(description = "AUTH-07 Invalid key on chat completions")
    public void invalidKey_chatCompletions_returns401() {
        Response r = ApiClient.withAuthorization(BAD_KEY)
                .contentType("application/json")
                .body(Payloads.cheapChat("any-model"))
                .post(ApiClient.CHAT_PATH);
        Asserts.status(r, 401);
    }

    @Test(description = "AUTH-08 Invalid key on text-to-speech")
    public void invalidKey_speech_returns401() {
        Response r = ApiClient.withAuthorization(BAD_KEY)
                .contentType("application/json")
                .body(Payloads.speech("any-model", "any-voice", "hello"))
                .post(ApiClient.SPEECH_PATH);
        Asserts.status(r, 401);
    }

    @Test(description = "AUTH-09 401 body follows OpenAI error format")
    public void unauthorizedBody_followsOpenAiErrorFormat() {
        Response r = ApiClient.withAuthorization(BAD_KEY).get(ApiClient.MODELS_PATH);
        Asserts.status(r, 401);
        Asserts.openAiError(r);
    }
}
