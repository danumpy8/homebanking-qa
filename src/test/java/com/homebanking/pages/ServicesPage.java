package com.homebanking.pages;

import com.homebanking.support.TestContext;
import com.microsoft.playwright.Download;
import com.microsoft.playwright.Locator;

public class ServicesPage extends BasePage {

    private final Locator form = page.locator("#service-payment-form");
    private final Locator service = form.getByLabel("Selecciona el Servicio");
    private final Locator details = page.locator("#service-details");
    private final Locator serviceName = page.locator("#service-name-display");
    private final Locator company = page.locator("#service-company-display");
    private final Locator amount = form.getByLabel("Monto a Pagar");
    private final Locator suggestedAmount = page.locator("#suggested-amount-text");
    private final Locator account = form.getByLabel("Cuenta a Debitar");
    private final Locator submit = button(form, "Pagar Servicio");
    private final Locator error = page.locator("#service-error");
    private final Locator success = page.locator(".payment-success-msg");
    private final Locator downloadReceipt = button(success, "Descargar Comprobante PDF");

    public ServicesPage(TestContext ctx) {
        super(ctx);
    }

    public void selectService(String name) {
        selectByText(service, name);
    }

    public void selectAccount(String accountName) {
        selectByText(account, accountName);
    }

    public void fillAmount(String value) {
        amount.fill(value);
    }

    public void submit() {
        submit.click();
    }

    public Download downloadReceipt() {
        return page.waitForDownload(downloadReceipt::click);
    }

    public Locator details() {
        return details;
    }

    public Locator serviceName() {
        return serviceName;
    }

    public Locator company() {
        return company;
    }

    public Locator amount() {
        return amount;
    }

    public Locator suggestedAmount() {
        return suggestedAmount;
    }

    public Locator error() {
        return error;
    }

    public Locator success() {
        return success;
    }
}
