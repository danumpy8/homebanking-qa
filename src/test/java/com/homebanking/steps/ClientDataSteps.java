package com.homebanking.steps;

import com.homebanking.pages.ClientDataPage;
import io.cucumber.java.en.Then;

import java.util.Map;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class ClientDataSteps {

    private final ClientDataPage clientData;

    public ClientDataSteps(ClientDataPage clientData) {
        this.clientData = clientData;
    }

    @Then("the following personal data is displayed:")
    public void personalData(Map<String, String> expected) {
        expected.forEach((field, value) -> assertThat(clientData.field(field)).hasText(value));
    }

    @Then("{int} accounts and {int} cards are listed")
    public void productsCount(int accounts, int cards) {
        assertThat(clientData.accounts()).hasCount(accounts);
        assertThat(clientData.cards()).hasCount(cards);
    }
}
