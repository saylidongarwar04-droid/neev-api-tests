package com.neev.api.base;

import org.testng.annotations.BeforeClass;

/** Base class for every test class that needs a real API key. */
public abstract class BaseTest {

    @BeforeClass(alwaysRun = true)
    public void checkPrerequisites() {
        TestContext.requireApiKey();
    }

    protected String model() {
        return TestContext.chatModel();
    }
}
