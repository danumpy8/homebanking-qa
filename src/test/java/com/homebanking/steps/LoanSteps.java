package com.homebanking.steps;

import com.homebanking.pages.LoanPage;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Entonces;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.assertj.core.api.Assertions.assertThat;

public class LoanSteps {

    private final LoanPage loan;

    public LoanSteps(LoanPage loan) {
        this.loan = loan;
    }

    @Cuando("solicita un préstamo de {string} en {string} cuotas acreditado en {string}")
    public void request(String amount, String installments, String account) {
        loan.selectDestination(account);
        loan.fillAmount(amount);
        loan.selectInstallments(installments);
        loan.submit();
    }

    @Cuando("elige {string} en el préstamo de {string}")
    public void actionOnLoan(String action, String amount) {
        loan.clickOnLoan(amount, action);
    }

    @Entonces("se lista un préstamo activo de {string}")
    public void loanIsListed(String amount) {
        assertThat(loan.loanByAmount(amount)).hasCount(1);
    }

    @Entonces("ya no se lista el préstamo de {string}")
    public void loanIsNotListed(String amount) {
        assertThat(loan.loanByAmount(amount)).hasCount(0);
    }

    @Entonces("el monto del préstamo es inválido")
    public void amountIsInvalid() {
        assertThat(loan.isAmountValid()).isFalse();
        assertThat(loan.modal()).isHidden();
    }
}
