package com.homebanking.steps;

import com.homebanking.pages.DashboardPage;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class DashboardSteps {

    private final DashboardPage dashboard;

    public DashboardSteps(DashboardPage dashboard) {
        this.dashboard = dashboard;
    }

    @When("the user hides the balance of {string}")
    public void hideBalance(String account) {
        dashboard.toggleBalance(account);
    }

    @When("the user resets the balances")
    public void resetBalances() {
        dashboard.resetBalances();
    }

    @Then("the balance of {string} is {string}")
    public void balanceIs(String account, String amount) {
        assertThat(dashboard.balance(account)).containsText(amount);
    }

    @Then("the balance of {string} is hidden")
    public void balanceIsHidden(String account) {
        assertThat(dashboard.balance(account)).hasClass(Pattern.compile("hidden-balance"));
    }

    @Then("{int} recent transactions are listed")
    public void recentTransactions(int count) {
        assertThat(dashboard.transactions()).hasCount(count);
    }
}
