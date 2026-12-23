package com.homebanking.pages;

import com.homebanking.support.TestContext;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class FixedDepositPage extends BasePage {

    private final Locator form = page.locator("#fixed-deposit-form");
    private final Locator source = form.getByLabel("Cuenta origen");
    private final Locator amount = form.getByLabel("Monto a invertir");
    private final Locator term = form.getByLabel("Plazo");
    private final Locator estimatedInterest = page.locator("#estimated-interest");
    private final Locator totalMaturity = page.locator("#total-maturity");
    private final Locator maturityDate = page.locator("#maturity-date");
    private final Locator submit = button(form, "Crear Plazo Fijo");
    private final Locator error = page.locator("#deposit-error");
    private final Locator activeDeposits = page.locator("#active-deposits-list .deposit-item");

    public FixedDepositPage(TestContext ctx) {
        super(ctx);
    }

    public void selectSource(String account) {
        selectByText(source, account);
    }

    public void fillAmount(String value) {
        amount.fill(value);
    }

    /** @param days 30 | 60 | 90 | 180 | 360 */
    public void selectTerm(String days) {
        term.selectOption(days);
    }

    public void submit() {
        submit.click();
    }

    /** Plazo fijo activo cuyo monto (sin interés) es {@code amount}, p.ej. "5.432,00". */
    public Locator depositByAmount(String amount) {
        return activeDeposits.filter(new Locator.FilterOptions()
                .setHas(page.locator(".deposit-amount-display", new Page.LocatorOptions().setHasText(amount))));
    }

    public void cancelDeposit(String amount) {
        button(depositByAmount(amount), "Cancelar").click();
    }

    public boolean isAmountValid() {
        return (Boolean) amount.evaluate("e => e.checkValidity()");
    }

    public Locator estimatedInterest() {
        return estimatedInterest;
    }

    public Locator totalMaturity() {
        return totalMaturity;
    }

    public Locator maturityDate() {
        return maturityDate;
    }

    public Locator error() {
        return error;
    }
}
