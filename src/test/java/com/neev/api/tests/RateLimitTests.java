package com.neev.api.tests;

import com.neev.api.base.BaseTest;
import com.neev.api.client.ApiClient;
import com.neev.api.config.Config;
import com.neev.api.utils.Asserts;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public class RateLimitTests extends BaseTest {

    /**
     * The docs do not publish a limit, so this test fires a burst at a free endpoint (GET /v1/models, no tokens used).
     * If no 429 is produced the test is SKIPPED, because absence of throttling is not a failure.
     */
    @Test(description = "RATE-01 Burst triggers 429 with Retry-After and recovers")
    public void burst_returns429_withRetryAfter_andRecovers() throws Exception {
        int burst = Config.rateBurst();
        ExecutorService pool = Executors.newFixedThreadPool(Math.min(burst, 20));
        Response throttled = null;
        try {
            List<Future<Response>> futures = new ArrayList<>();
            for (int i = 0; i < burst; i++) {
                futures.add(pool.submit(ApiClient::listModels));
            }
            for (Future<Response> f : futures) {
                Response r = f.get(60, TimeUnit.SECONDS);
                Asserts.noServerError(r);
                if (r.statusCode() == 429 && throttled == null) {
                    throttled = r;
                }
            }
        } finally {
            pool.shutdownNow();
        }

        if (throttled == null) {
            throw new SkipException("No 429 returned for a burst of " + burst + " requests; raise NEEV_RATE_BURST to try again");
        }

        Asserts.openAiError(throttled);
        String retryAfter = throttled.getHeader("Retry-After");
        long waitSeconds = 2;
        if (retryAfter != null) {
            try {
                waitSeconds = Math.min(Long.parseLong(retryAfter.trim()), 30);
            } catch (NumberFormatException ignored) {
                // Retry-After may be an HTTP date; fall back to the default wait
            }
        } else {
            System.out.println("WARNING: 429 returned without a Retry-After header (docs say it is 'typically' present)");
        }

        Thread.sleep(waitSeconds * 1000);
        Response after = ApiClient.listModels();
        Assert.assertEquals(after.statusCode(), 200, "Request should succeed after waiting out the rate limit");
    }
}
