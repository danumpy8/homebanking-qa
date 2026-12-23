package com.homebanking.pages;

import com.homebanking.support.Config;
import com.homebanking.support.TestContext;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.options.WaitForSelectorState;

public class LoginPage extends BasePage {

    private final Locator form = page.locator("#login-form");
    private final Locator username = form.getByLabel("Usuario");
    private final Locator password = form.getByLabel("Contraseña");
    private final Locator rememberMe = form.getByLabel("Recordarme");
    private final Locator loginButton = button(form, "Ingresar");
    private final Locator error = page.locator("#login-error");
    private final Locator view = page.locator("#login-view");

    public LoginPage(TestContext ctx) {
        super(ctx);
    }

    public void open() {
        page.navigate(Config.get("baseUrl"));
    }

    public void reload() {
        page.reload();
    }

    public void login(String user, String pass) {
        username.fill(user);
        password.fill(pass);
        loginButton.click();
        page.locator("#login-btn.loading").waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.DETACHED));
    }

    public void checkRememberMe() {
        rememberMe.check();
    }

    public Locator error() {
        return error;
    }

    public Locator view() {
        return view;
    }
}
