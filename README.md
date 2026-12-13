# NeevCloud Model API - Automated Test Suite

Automated tests for the NeevCloud Model API (`https://inference.ai.neevcloud.com`), written in Java.
Covers functional, negative and edge-case scenarios: invalid inputs, auth failures, rate limits and malformed requests.

The full list of test cases (90 rows, with IDs, expected results and automation status) is in
`NeevCloud_ModelAPI_TestCases.xlsx`. Every test method carries its test-case ID, e.g. `@Test(description = "CHAT-N16 ...")`.

## Approach

| Decision | Reason |
|---|---|
| Java 11 + TestNG + REST Assured | The Model API is plain REST/JSON. Selenium drives a browser and cannot assert status codes, headers or JSON, so it is not used for API checks. |
| Expected results come from the public docs only | Where the docs say "400 for invalid parameters" the test asserts exactly 400. Where behaviour is unspecified (unknown model, wrong HTTP method, wrong Content-Type) it asserts "any 4xx". |
| Models discovered at runtime | `GET /v1/models` is used to pick a chat-capable model, so the suite does not hard-code model names. |
| Optional features skip instead of fail | Streaming, tools, JSON mode and `n > 1` depend on the model. If the model returns 400 for them, the test is reported as skipped. |
| Cheap requests | Prompts are tiny and `max_tokens` is low (negative tests use 1) to protect credits. |
| Key is never logged | The `Authorization` header is blacklisted in REST Assured logging. |

## Layout

```
src/test/java/com/neev/api/
  config/   Config            settings from -D properties or environment variables
  client/   ApiClient         one place that builds requests (auth, base URL, timeouts)
  base/     BaseTest, TestContext   skip logic and shared model lookup
  utils/    Payloads, Asserts       request builders and common assertions
  tests/    AuthTests, ModelsTests, ChatCompletionFunctionalTests,
            ChatCompletionNegativeTests, ChatCompletionEdgeTests,
            SpeechTests, RateLimitTests
src/test/resources/testng.xml     suite definition
```

## Setup

Requirements: JDK 11+ and Maven 3.8+.

```bash
export NEEV_API_KEY="sk-nc-..."          # required (Windows: set NEEV_API_KEY=...)
# optional
export NEEV_MODEL="<model id>"           # force a chat model (default: first chat-capable model from /v1/models)
export NEEV_TTS_MODEL="<tts model id>"   # needed for text-to-speech functional tests
export NEEV_TTS_VOICE="<voice name>"
export NEEV_RATE_BURST=40                # size of the rate-limit burst
export NEEV_BASE_URL="https://inference.ai.neevcloud.com"
```

Create the API key in the console under AI Inference > Security > API Keys. Never commit it.

## Run

```bash
mvn clean test                                   # whole suite
mvn test -Dtest=AuthTests                        # one class
mvn test -Dtest=ChatCompletionNegativeTests#missingModel_returns400   # one test
mvn test -DNEEV_API_KEY=sk-nc-...                # key passed on the command line
```

Reports: `target/surefire-reports/` (HTML and XML). Failed requests print the request and response (without the key).

If `NEEV_API_KEY` is missing, key-dependent tests are skipped, and the auth tests that use a fake key still run.

## Assumptions and known gaps

1. Rate-limit thresholds are not documented. `RATE-01` fires a burst at `GET /v1/models` (costs no tokens) and is skipped if no 429 appears. When a 429 does appear it checks the error body, the `Retry-After` header, and that a request succeeds after waiting.
2. The docs list 401 for a bad key on every endpoint, and 403 for speech. The suite asserts 401 for invalid or missing keys.
3. Text-to-speech model and voice names are not in the docs, so they are supplied through environment variables.
4. The revoked-key case (AUTH-10) and 503 handling (RATE-02) cannot be automated reliably and are manual.
5. `/v1/responses` and `/anthropic/v1/messages` are mentioned in the docs but are not covered yet (RESP-*, ANTH-* in the sheet).
6. Seed determinism (CHAT-F13), vision input (CHAT-F18) and a >10 MB payload (CHAT-E06) are planned, not implemented.
7. Tests were written from documentation and have not yet been run against the live API. Expect to adjust a few expected status codes after the first real run; record them in the Excel sheet.

## UI tests (Selenium)

Browser tests for the console at `https://console.ai.neevcloud.com`, kept apart from the API suite so the API run stays fast.

```
src/test/java/com/neev/ui/
  base/    DriverFactory, BaseUiTest     Chrome setup, one browser per test, screenshot on failure (target/screenshots)
  pages/   Locators, BasePage, LoginPage, DashboardPage, ApiKeysPage, PlaygroundPage
  tests/   LoginUiTests, ApiKeysUiTests, PlaygroundUiTests
src/test/resources/testng-ui.xml
```

Extra settings:

```bash
export NEEV_UI_USER="you@example.com"      # needed for logged-in tests
export NEEV_UI_PASSWORD="..."
export NEEV_HEADLESS=true                  # optional, run Chrome without a window
export NEEV_API_KEY="sk-nc-..."            # only for the hybrid UI + API checks if you want to reuse it
```

Run: `mvn clean test -DsuiteXmlFile=src/test/resources/testng-ui.xml`

Requires Google Chrome. Selenium 4 downloads the matching chromedriver automatically.

What is covered: login page (anonymous), invalid and empty login, valid login, API Keys page (create, list, empty name, key works against the API, revoked key returns 401), Model Playground (panels visible, prompt run shows metrics, empty prompt).

UI-specific assumptions:
1. The locators were written without access to the console HTML (it is a JavaScript app behind login). They use visible text from the docs (`AI Inference > Security > API Keys`, `Create New API Key`), input types and ARIA roles. All of them are in `Locators.java`; if a test fails with "no such element" or a timeout, inspect the element in Chrome DevTools and fix that one line.
2. Login with 2FA, captcha, OTP or Google SSO is not handled.
3. Tests that create API keys use a unique name (`qa-auto-<time>`) and try to revoke it again. If cleanup fails, a warning is printed; delete the key manually.
