package com.neev.api.config;

/** Central place for all settings. Values come from -D system properties first, then environment variables. */
public final class Config {

    private Config() { }

    private static String read(String key, String defaultValue) {
        String value = System.getProperty(key);
        if (value == null || value.isBlank() || value.equals("${env." + key + "}")) {
            value = System.getenv(key);
        }
        return (value == null || value.isBlank()) ? defaultValue : value.trim();
    }

    public static String apiKey()    { return read("NEEV_API_KEY", ""); }
    public static String baseUrl()   { return read("NEEV_BASE_URL", "https://inference.ai.neevcloud.com"); }
    /** Optional: force a chat model. If empty, the first chat-capable model from GET /v1/models is used. */
    public static String chatModel() { return read("NEEV_MODEL", ""); }
    public static String ttsModel()  { return read("NEEV_TTS_MODEL", ""); }
    public static String ttsVoice()  { return read("NEEV_TTS_VOICE", ""); }
    /** Only needed when authenticating with an access token instead of an API key. */
    public static String orgId()     { return read("NEEV_ORG_ID", ""); }
    public static String projectId() { return read("NEEV_PROJECT_ID", ""); }
    public static int rateBurst()    { return Integer.parseInt(read("NEEV_RATE_BURST", "40")); }

    // ---- UI (Selenium) settings ----
    public static String consoleUrl() { return read("NEEV_CONSOLE_URL", "https://console.ai.neevcloud.com"); }
    public static String uiUser()     { return read("NEEV_UI_USER", ""); }
    public static String uiPassword() { return read("NEEV_UI_PASSWORD", ""); }
    public static boolean headless()  { return Boolean.parseBoolean(read("NEEV_HEADLESS", "false")); }
}
