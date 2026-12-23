package com.homebanking.support;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.PlaywrightAssertions;

/** Estado de un escenario. PicoContainer crea una instancia nueva por escenario y la inyecta. */
public class TestContext {

    private final BrowserContext context;
    private final Page page;

    public TestContext() {
        context = BrowserManager.browser().newContext(new Browser.NewContextOptions()
                .setViewportSize(1440, 900)
                .setAcceptDownloads(true));
        context.setDefaultTimeout(Config.timeoutMs());
        page = context.newPage();
        PlaywrightAssertions.setDefaultAssertionTimeout(Config.timeoutMs());
    }

    public Page page() {
        return page;
    }

    public void close() {
        context.close();
    }
}
