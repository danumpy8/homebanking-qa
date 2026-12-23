package com.homebanking.steps;

import com.homebanking.pages.CardsPage;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Entonces;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class CardsSteps {

    private final CardsPage cards;

    public CardsSteps(CardsPage cards) {
        this.cards = cards;
    }

    @Cuando("genera una tarjeta virtual para {string}")
    public void generate(String account) {
        int before = cards.cards().count();
        cards.selectAccount(account);
        cards.generate();
        assertThat(cards.cards()).hasCount(before + 1);
    }

    @Cuando("elimina la primera tarjeta")
    public void deleteFirst() {
        cards.deleteFirstCard();
    }

    @Entonces("se muestra una tarjeta vinculada a {string}")
    public void cardLinkedTo(String accountSuffix) {
        assertThat(cards.cards()).hasCount(1);
        assertThat(cards.cardStatus()).containsText(accountSuffix);
    }

    @Entonces("se listan {int} tarjetas virtuales")
    public void cardsCount(int count) {
        assertThat(cards.cards()).hasCount(count);
    }

    @Entonces("no hay tarjetas virtuales")
    public void noCards() {
        assertThat(cards.emptyState()).containsText("No tienes una tarjeta virtual activa");
    }

    @Entonces("no se permite generar otra tarjeta")
    public void cannotGenerate() {
        assertThat(cards.generateButton()).isHidden();
    }
}
