package com.homebanking.steps;

import com.homebanking.pages.DashboardPage;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Entonces;

import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class DashboardSteps {

    private final DashboardPage dashboard;

    public DashboardSteps(DashboardPage dashboard) {
        this.dashboard = dashboard;
    }

    @Cuando("oculta el saldo de {string}")
    public void hideBalance(String account) {
        dashboard.toggleBalance(account);
    }

    @Cuando("restablece los saldos")
    public void resetBalances() {
        dashboard.resetBalances();
    }

    @Entonces("el saldo de {string} es {string}")
    public void balanceIs(String account, String amount) {
        assertThat(dashboard.balance(account)).containsText(amount);
    }

    @Entonces("el saldo de {string} está oculto")
    public void balanceIsHidden(String account) {
        assertThat(dashboard.balance(account)).hasClass(Pattern.compile("hidden-balance"));
    }

    @Entonces("se listan {int} movimientos recientes")
    public void recentTransactions(int count) {
        assertThat(dashboard.transactions()).hasCount(count);
    }
}
