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

    @When("el usuario simula un plazo fijo de {string} a {string} días")
    public void simulate(String amount, String days) {
        deposit.fillAmount(amount);
        deposit.selectTerm(days);
    }

    @When("el usuario constituye un plazo fijo desde {string} por {string} a {string} días")
    public void create(String account, String amount, String days) {
        deposit.selectSource(account);
        simulate(amount, days);
        deposit.submit();
    }

    @When("el usuario cancela el plazo fijo de {string}")
    public void cancel(String amount) {
        deposit.cancelDeposit(amount);
    }

    @Then("el interés estimado es {string} y el total al vencimiento {string}")
    public void interestIs(String interest, String total) {
        assertThat(deposit.estimatedInterest()).containsText(interest);
        assertThat(deposit.totalMaturity()).containsText(total);
    }

    @Then("se lista un plazo fijo activo de {string}")
    public void depositIsListed(String amount) {
        assertThat(deposit.depositByAmount(amount)).hasCount(1);
    }

    @Then("ya no se lista el plazo fijo de {string}")
    public void depositIsNotListed(String amount) {
        assertThat(deposit.depositByAmount(amount)).hasCount(0);
    }

    @Then("se muestra el error de plazo fijo {string}")
    public void errorIsShown(String message) {
        assertThat(deposit.error()).containsText(message);
    }

    @Then("el monto del plazo fijo es inválido")
    public void amountIsInvalid() {
        assertThat(deposit.isAmountValid()).isFalse();
        assertThat(deposit.modal()).isHidden();
    }
}
