package com.homebanking.steps;

import com.homebanking.pages.FixedDepositPage;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Entonces;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.assertj.core.api.Assertions.assertThat;

public class FixedDepositSteps {

    private final FixedDepositPage deposit;

    public FixedDepositSteps(FixedDepositPage deposit) {
        this.deposit = deposit;
    }

    @Cuando("simula un plazo fijo de {string} a {string} días")
    public void simulate(String amount, String days) {
        deposit.fillAmount(amount);
        deposit.selectTerm(days);
    }

    @Cuando("constituye un plazo fijo desde {string} por {string} a {string} días")
    public void create(String account, String amount, String days) {
        deposit.selectSource(account);
        simulate(amount, days);
        deposit.submit();
    }

    @Cuando("cancela el plazo fijo de {string}")
    public void cancel(String amount) {
        deposit.cancelDeposit(amount);
    }

    @Entonces("el interés estimado es {string} y el total al vencimiento {string}")
    public void interestIs(String interest, String total) {
        assertThat(deposit.estimatedInterest()).containsText(interest);
        assertThat(deposit.totalMaturity()).containsText(total);
    }

    @Entonces("se lista un plazo fijo activo de {string}")
    public void depositIsListed(String amount) {
        assertThat(deposit.depositByAmount(amount)).hasCount(1);
    }

    @Entonces("ya no se lista el plazo fijo de {string}")
    public void depositIsNotListed(String amount) {
        assertThat(deposit.depositByAmount(amount)).hasCount(0);
    }

    @Entonces("se muestra el error de plazo fijo {string}")
    public void errorIsShown(String message) {
        assertThat(deposit.error()).containsText(message);
    }

    @Entonces("el monto del plazo fijo es inválido")
    public void amountIsInvalid() {
        assertThat(deposit.isAmountValid()).isFalse();
        assertThat(deposit.modal()).isHidden();
    }
}
