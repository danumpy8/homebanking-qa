package com.homebanking.steps;

import com.homebanking.pages.LoanPage;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.assertj.core.api.Assertions.assertThat;

public class LoanSteps {

    private final LoanPage loan;

    public LoanSteps(LoanPage loan) {
        this.loan = loan;
    }

    @When("the user requests a loan of {string} in {string} installments credited to {string}")
    public void request(String amount, String installments, String account) {
        loan.selectDestination(account);
        loan.fillAmount(amount);
        loan.selectInstallments(installments);
        loan.submit();
    }

    @When("the user selects {string} on the loan of {string}")
    public void actionOnLoan(String action, String amount) {
        loan.clickOnLoan(amount, action);
    }

    @Then("an active loan of {string} is listed")
    public void loanIsListed(String amount) {
        assertThat(loan.loanByAmount(amount)).hasCount(1);
    }

    @Then("the loan of {string} is no longer listed")
    public void loanIsNotListed(String amount) {
        assertThat(loan.loanByAmount(amount)).hasCount(0);
    }

    @Then("the loan amount is invalid")
    public void amountIsInvalid() {
        assertThat(loan.isAmountValid()).isFalse();
        assertThat(loan.modal()).isHidden();
    }
}
