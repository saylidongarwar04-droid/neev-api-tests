package com.neev.api.tests;

import com.neev.api.base.BaseTest;
import com.neev.api.client.ApiClient;
import com.neev.api.config.Config;
import com.neev.api.utils.Asserts;
import com.neev.api.utils.Payloads;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

import java.util.Map;

public class SpeechTests extends BaseTest {

    private static final String TEXT = "Hello from the automation suite.";

    private void requireTtsConfig() {
        if (Config.ttsModel().isEmpty() || Config.ttsVoice().isEmpty()) {
            throw new SkipException("Set NEEV_TTS_MODEL and NEEV_TTS_VOICE to run text-to-speech tests");
        }
    }

    private Map<String, Object> body() {
        return Payloads.speech(Config.ttsModel(), Config.ttsVoice(), TEXT);
    }

    @Test(description = "TTS-01 Valid request returns MP3")
    public void validRequest_returnsMp3() {
        requireTtsConfig();
        Response r = ApiClient.speech(body());
        Asserts.status(r, 200);
        Assert.assertTrue(r.contentType().contains("audio/mpeg"), "Content-Type was " + r.contentType());
        Assert.assertTrue(r.asByteArray().length > 0, "Audio body is empty");
    }

    @Test(description = "TTS-02 speed lower boundary 0.25")
    public void speedLowerBound_returns200() {
        requireTtsConfig();
        Map<String, Object> b = body();
        b.put("speed", 0.25);
        Asserts.status(ApiClient.speech(b), 200);
    }

    @Test(description = "TTS-03 speed upper boundary 4")
    public void speedUpperBound_returns200() {
        requireTtsConfig();
        Map<String, Object> b = body();
        b.put("speed", 4);
        Asserts.status(ApiClient.speech(b), 200);
    }

    @Test(description = "TTS-04 speed below minimum")
    public void speedBelowMin_returns400() {
        requireTtsConfig();
        Map<String, Object> b = body();
        b.put("speed", 0.1);
        Asserts.badRequest(ApiClient.speech(b));
    }

    @Test(description = "TTS-05 speed above maximum")
    public void speedAboveMax_returns400() {
        requireTtsConfig();
        Map<String, Object> b = body();
        b.put("speed", 4.5);
        Asserts.badRequest(ApiClient.speech(b));
    }

    @Test(description = "TTS-06 Missing model")
    public void missingModel_returns400() {
        Map<String, Object> b = Payloads.speech("x", "x", TEXT);
        b.remove("model");
        Asserts.badRequest(ApiClient.speech(b));
    }

    @Test(description = "TTS-07 Missing voice")
    public void missingVoice_returns400() {
        Map<String, Object> b = Payloads.speech("x", "x", TEXT);
        b.remove("voice");
        Asserts.badRequest(ApiClient.speech(b));
    }

    @Test(description = "TTS-08 Missing input")
    public void missingInput_returns400() {
        Map<String, Object> b = Payloads.speech("x", "x", TEXT);
        b.remove("input");
        Asserts.badRequest(ApiClient.speech(b));
    }

    @Test(description = "TTS-09 Unsupported response_format")
    public void unsupportedResponseFormat_returns400() {
        requireTtsConfig();
        Map<String, Object> b = body();
        b.put("response_format", "wav");
        Asserts.badRequest(ApiClient.speech(b));
    }

    @Test(description = "TTS-10 Empty input text")
    public void emptyInput_returnsClientError() {
        requireTtsConfig();
        Map<String, Object> b = body();
        b.put("input", "");
        Asserts.clientError(ApiClient.speech(b));
    }
}
