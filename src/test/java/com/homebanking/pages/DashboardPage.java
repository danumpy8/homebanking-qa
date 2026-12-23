package com.homebanking.pages;

import com.homebanking.support.TestContext;
import com.microsoft.playwright.Locator;

import java.util.Map;

public class DashboardPage extends BasePage {

    private static final Map<String, String> ACCOUNT_KEYS = Map.of(
            "Cuenta Corriente", "checking",
            "Caja de Ahorro", "savings",
            "Tarjeta de Crédito", "credit");

    private final Locator userName = page.locator("#user-name");
    private final Locator logoutButton = button(page.locator(".navbar"), "Salir");
    private final Locator resetButton = button(page.locator("#dashboard-section"), "Restablecer Saldos");
    private final Locator transactions = page.locator("#recent-transactions .transaction-item");

    public DashboardPage(TestContext ctx) {
        super(ctx);
    }

    public Locator userName() {
        return userName;
    }

    public void logout() {
        logoutButton.click();
    }

    public void resetBalances() {
        resetButton.click();
    }

    public Locator balance(String accountName) {
        return page.locator("[data-balance='" + ACCOUNT_KEYS.get(accountName) + "'] .balance-amount");
    }

    public void toggleBalance(String accountName) {
        page.locator(".toggle-balance[data-account='" + ACCOUNT_KEYS.get(accountName) + "']").click();
    }

    public Locator transactions() {
        return transactions;
    }
}
