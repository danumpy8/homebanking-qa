package com.homebanking.support;

import com.microsoft.playwright.Page;
import io.cucumber.java.After;
import io.cucumber.java.Scenario;

public class Hooks {

    private final TestContext ctx;

    public Hooks(TestContext ctx) {
        this.ctx = ctx;
    }

    /** Si el escenario falla adjunta un screenshot (Allure lo toma vía el plugin de Cucumber). */
    @After
    public void tearDown(Scenario scenario) {
        try {
            if (scenario.isFailed()) {
                byte[] png = ctx.page().screenshot(new Page.ScreenshotOptions().setFullPage(true));
                scenario.attach(png, "image/png", "Screenshot - " + scenario.getName());
            }
        } finally {
            ctx.close();
        }
    }
}
