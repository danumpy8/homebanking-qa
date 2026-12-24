package com.homebanking.steps;

import com.homebanking.pages.DashboardPage;
import com.homebanking.pages.LoginPage;
import com.homebanking.support.Config;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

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

    @Given("the user is logged in")
    public void userIsLoggedIn() {
        login.open();
        login.login(Config.get("user"), Config.get("password"));
        assertThat(dashboard.userName()).isVisible();
    }

    @When("the user navigates to {string}")
    public void navigateTo(String menuOption) {
        assertThat(dashboard.goTo(menuOption)).hasClass(Pattern.compile("active"));
    }

    @When("the user confirms the operation")
    public void confirm() {
        dashboard.confirmModal();
    }

    @When("the user cancels the operation")
    public void cancel() {
        dashboard.cancelModal();
    }

    @Then("the {string} modal is displayed")
    public void modalIsShown(String title) {
        assertThat(dashboard.modal()).isVisible();
        assertThat(dashboard.modalTitle()).hasText(title);
    }

    @Then("the confirmation modal is closed")
    public void modalIsClosed() {
        assertThat(dashboard.modal()).isHidden();
    }

    @Then("the message {string} is displayed")
    public void toastIsShown(String message) {
        assertThat(dashboard.toast()).containsText(message);
    }
}
