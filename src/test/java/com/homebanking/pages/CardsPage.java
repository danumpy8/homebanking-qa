package com.homebanking.pages;

import com.homebanking.support.TestContext;
import com.microsoft.playwright.Locator;

public class CardsPage extends BasePage {

    private final Locator section = page.locator("#cards-section");
    private final Locator account = section.getByLabel("Sincronizar con cuenta");
    private final Locator generateButton = button(section, "Generar Nueva Tarjeta");
    private final Locator cards = page.locator("#virtual-cards-list .premium-virtual-card");
    private final Locator emptyState = page.locator("#virtual-cards-list .empty-state");

    public CardsPage(TestContext ctx) {
        super(ctx);
    }

    public void selectAccount(String accountName) {
        selectByText(account, accountName);
    }

    public void generate() {
        generateButton.click();
    }

    public void deleteFirstCard() {
        button(cards.first(), "Eliminar").click();
    }

    public Locator cards() {
        return cards;
    }

    public Locator cardNumber() {
        return cards.first().locator(".card-number-display");
    }

    public Locator cardStatus() {
        return cards.first().locator(".card-status-badge");
    }

    public Locator emptyState() {
        return emptyState;
    }

    public Locator generateButton() {
        return generateButton;
    }
}
