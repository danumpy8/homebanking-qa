package com.homebanking.steps;

import com.homebanking.pages.ClientDataPage;
import io.cucumber.java.es.Entonces;

import java.util.Map;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class ClientDataSteps {

    private static final Map<String, String> FIELDS = Map.of(
            "Nombre", "name",
            "DNI", "dni",
            "Email", "email",
            "Teléfono", "phone",
            "Dirección", "address");

    private final ClientDataPage clientData;

    public ClientDataSteps(ClientDataPage clientData) {
        this.clientData = clientData;
    }

    @Entonces("se muestran los datos personales:")
    public void personalData(Map<String, String> expected) {
        expected.forEach((label, value) -> assertThat(clientData.field(FIELDS.get(label))).hasText(value));
    }

    @Entonces("se listan {int} cuentas y {int} tarjetas")
    public void productsCount(int accounts, int cards) {
        assertThat(clientData.accounts()).hasCount(accounts);
        assertThat(clientData.cards()).hasCount(cards);
    }
}
