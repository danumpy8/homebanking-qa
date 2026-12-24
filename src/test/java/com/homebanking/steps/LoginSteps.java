package com.homebanking.steps;

import com.homebanking.pages.DashboardPage;
import com.homebanking.pages.LoginPage;
import com.homebanking.support.Config;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class LoginSteps {

    private final LoginPage login;
    private final DashboardPage dashboard;

    public LoginSteps(LoginPage login, DashboardPage dashboard) {
        this.login = login;
        this.dashboard = dashboard;
    }

    @Given("the user is on the login page")
    public void openLogin() {
        login.open();
    }

    @When("the user logs in with valid credentials")
    public void loginWithValidCredentials() {
        login.login(Config.get("user"), Config.get("password"));
    }

    @When("the user logs in with valid credentials and remembers the session")
    public void loginRemembering() {
        login.checkRememberMe();
        loginWithValidCredentials();
    }

    @When("the user logs in with username {string} and password {string}")
    public void loginWith(String user, String password) {
        login.login(user, password);
    }

    @When("the user logs in {int} times with username {string} and password {string}")
    public void loginTimes(int times, String user, String password) {
        for (int i = 0; i < times; i++) {
            login.login(user, password);
        }
    }

    @When("the user reloads the page")
    public void reload() {
        login.reload();
    }

    @When("the user logs out")
    public void logout() {
        dashboard.logout();
        dashboard.confirmModal();
    }

    @Then("the user enters the home banking as {string}")
    public void isLoggedInAs(String name) {
        assertThat(dashboard.userName()).hasText(name);
    }

    @Then("the login error {string} is displayed")
    public void loginErrorIsShown(String message) {
        assertThat(login.error()).containsText(message);
    }

    @Then("the login page is displayed")
    public void loginPageIsShown() {
        assertThat(login.view()).hasClass(Pattern.compile("active"));
    }
}
