package com.homebanking.steps;

import com.homebanking.pages.DashboardPage;
import com.homebanking.pages.LoginPage;
import com.homebanking.support.Config;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;

import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class LoginSteps {

    private final LoginPage login;
    private final DashboardPage dashboard;

    public LoginSteps(LoginPage login, DashboardPage dashboard) {
        this.login = login;
        this.dashboard = dashboard;
    }

    @Dado("que el usuario está en la página de login")
    public void openLogin() {
        login.open();
    }

    @Cuando("ingresa con las credenciales válidas")
    public void loginWithValidCredentials() {
        login.login(Config.get("user"), Config.get("password"));
    }

    @Cuando("ingresa con las credenciales válidas recordando la sesión")
    public void loginRemembering() {
        login.checkRememberMe();
        loginWithValidCredentials();
    }

    @Cuando("ingresa con usuario {string} y contraseña {string}")
    public void loginWith(String user, String password) {
        login.login(user, password);
    }

    @Cuando("ingresa {int} veces con usuario {string} y contraseña {string}")
    public void loginTimes(int times, String user, String password) {
        for (int i = 0; i < times; i++) {
            login.login(user, password);
        }
    }

    @Cuando("recarga la página")
    public void reload() {
        login.reload();
    }

    @Cuando("cierra sesión")
    public void logout() {
        dashboard.logout();
        dashboard.confirmModal();
    }

    @Entonces("accede al home banking como {string}")
    public void isLoggedInAs(String name) {
        assertThat(dashboard.userName()).hasText(name);
    }

    @Entonces("se muestra el error de login {string}")
    public void loginErrorIsShown(String message) {
        assertThat(login.error()).containsText(message);
    }

    @Entonces("se muestra la página de login")
    public void loginPageIsShown() {
        assertThat(login.view()).hasClass(Pattern.compile("active"));
    }
}
