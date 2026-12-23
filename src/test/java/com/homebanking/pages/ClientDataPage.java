package com.homebanking.pages;

import com.homebanking.support.TestContext;
import com.microsoft.playwright.Locator;

public class ClientDataPage extends BasePage {

    private final Locator accounts = page.locator("#client-accounts-list .account-info");
    private final Locator cards = page.locator("#client-cards-list .card-info");

    public ClientDataPage(TestContext ctx) {
        super(ctx);
    }

    /** @param field name | dni | email | phone | address (sufijo del id client-*) */
    public Locator field(String field) {
        return page.locator("#client-" + field);
    }

    public Locator accounts() {
        return accounts;
    }

    public Locator cards() {
        return cards;
    }
}
