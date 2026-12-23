package com.homebanking.pages;

import com.homebanking.support.TestContext;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class LoanPage extends BasePage {

    private final Locator form = page.locator("#loan-form");
    private final Locator destination = form.getByLabel("Cuenta destino");
    private final Locator amount = form.getByLabel("Monto a solicitar");
    private final Locator installments = form.getByLabel("Cuotas");
    private final Locator submit = button(form, "Solicitar Préstamo");
    private final Locator error = page.locator("#loan-error");
    private final Locator activeLoans = page.locator("#active-loans-list .deposit-item");

    public LoanPage(TestContext ctx) {
        super(ctx);
    }

    public void selectDestination(String account) {
        selectByText(destination, account);
    }

    public void fillAmount(String value) {
        amount.fill(value);
    }

    /** @param count 6 | 12 | 18 | 24 */
    public void selectInstallments(String count) {
        installments.selectOption(count);
    }

    public void submit() {
        submit.click();
    }

    /** Préstamo activo cuyo capital es {@code amount}, p.ej. "12.345,00". */
    public Locator loanByAmount(String amount) {
        return activeLoans.filter(new Locator.FilterOptions()
                .setHas(page.locator(".deposit-amount-display", new Page.LocatorOptions().setHasText(amount))));
    }

    /** @param action "Desistir" | "Pagar Total" */
    public void clickOnLoan(String amount, String action) {
        button(loanByAmount(amount), action).click();
    }

    public boolean isAmountValid() {
        return (Boolean) amount.evaluate("e => e.checkValidity()");
    }

    public Locator error() {
        return error;
    }
}
