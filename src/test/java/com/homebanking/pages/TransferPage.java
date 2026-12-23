package com.homebanking.pages;

import com.homebanking.support.TestContext;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.options.SelectOption;

public class TransferPage extends BasePage {

    private final Locator form = page.locator("#transfer-form");
    private final Locator type = form.getByLabel("Tipo de transferencia");
    private final Locator source = form.getByLabel("Cuenta origen");
    private final Locator ownDestination = form.getByLabel("Cuenta destino");
    private final Locator thirdPartyDestination = form.getByLabel("CBU/Alias destino");
    private final Locator amount = form.getByLabel("Monto");
    private final Locator description = form.getByLabel("Descripción");
    private final Locator submit = button(form, "Transferir");
    private final Locator error = page.locator("#transfer-error");

    public TransferPage(TestContext ctx) {
        super(ctx);
    }

    /** @param typeLabel "Entre mis cuentas" | "A terceros" */
    public void selectType(String typeLabel) {
        type.selectOption(new SelectOption().setLabel(typeLabel));
    }

    public void selectSource(String account) {
        selectByText(source, account);
    }

    public void selectOwnDestination(String account) {
        selectByText(ownDestination, account);
    }

    public void fillThirdPartyDestination(String cbuOrAlias) {
        thirdPartyDestination.fill(cbuOrAlias);
    }

    public void fillAmount(String value) {
        amount.fill(value);
    }

    public void fillDescription(String value) {
        description.fill(value);
    }

    public void submit() {
        submit.click();
    }

    public Locator error() {
        return error;
    }
}
