package com.homebanking.support;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Playwright;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Un Playwright + Browser por hilo (Playwright no es thread-safe).
 * Cada escenario abre su propio BrowserContext, por lo que los escenarios quedan aislados.
 */
public final class BrowserManager {

    private static final List<Playwright> INSTANCES = new CopyOnWriteArrayList<>();
    private static final ThreadLocal<Browser> BROWSER = ThreadLocal.withInitial(BrowserManager::launch);

    static {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> INSTANCES.forEach(Playwright::close)));
    }

    private BrowserManager() {
    }

    public static Browser browser() {
        return BROWSER.get();
    }

    private static Browser launch() {
        Playwright playwright = Playwright.create();
        INSTANCES.add(playwright);
        BrowserType type = switch (Config.get("browser")) {
            case "firefox" -> playwright.firefox();
            case "webkit" -> playwright.webkit();
            default -> playwright.chromium();
        };
        return type.launch(new BrowserType.LaunchOptions().setHeadless(Config.headless()));
    }
}
