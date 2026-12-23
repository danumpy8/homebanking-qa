package com.homebanking.steps;

import com.homebanking.pages.DashboardPage;
import com.homebanking.pages.LoginPage;
import com.homebanking.support.Config;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;

import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/** Pasos reutilizados por varias funcionalidades: sesión, menú, modal y notificaciones. */
public class CommonSteps {

    private final LoginPage login;
    private final DashboardPage dashboard;

    public CommonSteps(LoginPage login, DashboardPage dashboard) {
        this.login = login;
        this.dashboard = dashboard;
    }

    @Dado("que el usuario inició sesión")
    public void userIsLoggedIn() {
        login.open();
        login.login(Config.get("user"), Config.get("password"));
        assertThat(dashboard.userName()).isVisible();
    }

    @Cuando("navega a {string}")
    public void navigateTo(String menuOption) {
        assertThat(dashboard.goTo(menuOption)).hasClass(Pattern.compile("active"));
    }

    @Cuando("confirma la operación")
    public void confirm() {
        dashboard.confirmModal();
    }

    @Cuando("cancela la operación")
    public void cancel() {
        dashboard.cancelModal();
    }

    @Entonces("se muestra el modal {string}")
    public void modalIsShown(String title) {
        assertThat(dashboard.modal()).isVisible();
        assertThat(dashboard.modalTitle()).hasText(title);
    }

    @Entonces("el modal de confirmación se cierra")
    public void modalIsClosed() {
        assertThat(dashboard.modal()).isHidden();
    }

    @Entonces("se muestra el mensaje {string}")
    public void toastIsShown(String message) {
        assertThat(dashboard.toast()).containsText(message);
    }
}
