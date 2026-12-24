package com.homebanking.steps;

import com.homebanking.pages.FixedDepositPage;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.assertj.core.api.Assertions.assertThat;

public class FixedDepositSteps {

    private final FixedDepositPage deposit;

    public FixedDepositSteps(FixedDepositPage deposit) {
        this.deposit = deposit;
    }

    @When("the user simulates a fixed deposit of {string} for {string} days")
    public void simulate(String amount, String days) {
        deposit.fillAmount(amount);
        deposit.selectTerm(days);
    }

    @When("the user creates a fixed deposit from {string} of {string} for {string} days")
    public void create(String account, String amount, String days) {
        deposit.selectSource(account);
        simulate(amount, days);
        deposit.submit();
    }

    @When("the user cancels the fixed deposit of {string}")
    public void cancel(String amount) {
        deposit.cancelDeposit(amount);
    }

    @Then("the estimated interest is {string} and the total at maturity is {string}")
    public void interestIs(String interest, String total) {
        assertThat(deposit.estimatedInterest()).containsText(interest);
        assertThat(deposit.totalMaturity()).containsText(total);
    }

    @Then("an active fixed deposit of {string} is listed")
    public void depositIsListed(String amount) {
        assertThat(deposit.depositByAmount(amount)).hasCount(1);
    }

    @Then("the fixed deposit of {string} is no longer listed")
    public void depositIsNotListed(String amount) {
        assertThat(deposit.depositByAmount(amount)).hasCount(0);
    }

    @Then("the fixed deposit error {string} is displayed")
    public void errorIsShown(String message) {
        assertThat(deposit.error()).containsText(message);
    }

    @Then("the fixed deposit amount is invalid")
    public void amountIsInvalid() {
        assertThat(deposit.isAmountValid()).isFalse();
        assertThat(deposit.modal()).isHidden();
    }
}
