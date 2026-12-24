package com.homebanking.steps;

import com.homebanking.pages.CardsPage;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class CardsSteps {

    private final CardsPage cards;

    public CardsSteps(CardsPage cards) {
        this.cards = cards;
    }

    @When("the user generates a virtual card for {string}")
    public void generate(String account) {
        int before = cards.cards().count();
        cards.selectAccount(account);
        cards.generate();
        assertThat(cards.cards()).hasCount(before + 1);
    }

    @When("the user deletes the first card")
    public void deleteFirst() {
        cards.deleteFirstCard();
    }

    @Then("a card linked to {string} is displayed")
    public void cardLinkedTo(String accountSuffix) {
        assertThat(cards.cards()).hasCount(1);
        assertThat(cards.cardStatus()).containsText(accountSuffix);
    }

    @Then("{int} virtual cards are listed")
    public void cardsCount(int count) {
        assertThat(cards.cards()).hasCount(count);
    }

    @Then("there are no virtual cards")
    public void noCards() {
        assertThat(cards.emptyState()).containsText("No tienes una tarjeta virtual activa");
    }

    @Then("generating another card is not allowed")
    public void cannotGenerate() {
        assertThat(cards.generateButton()).isHidden();
    }
}
