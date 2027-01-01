package com.homebanking.support;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Playwright;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Un Playwright + Browser por hilo (Playwright no es thread-safe).
 * Cada escenario abre su propio BrowserContext, por lo que los escenarios quedan aislados.
 */
public final class BrowserManager {

    private static final List<Playwright> INSTANCES = new CopyOnWriteArrayList<>();
    private static final AtomicInteger WINDOWS = new AtomicInteger();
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
        BrowserType.LaunchOptions options = new BrowserType.LaunchOptions().setHeadless(Config.headless());
        if (!Config.headless()) {
            options.setSlowMo(Config.slowMo());
            if (type.name().equals("chromium")) options.setArgs(windowArgs());
        }
        return type.launch(options);
    }

    /** Reparte las ventanas en una cuadrícula de 2x2, una por hilo, para verlas todas a la vez. */
    private static List<String> windowArgs() {
        int window = WINDOWS.getAndIncrement() % 4;
        int x = window % 2 * 1460;
        int y = window / 2 * 1000;
        return List.of("--force-device-scale-factor=" + Config.get("windowScale"), "--window-position=" + x + "," + y);
    }
}
