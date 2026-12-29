package com.homebanking.steps;

import com.homebanking.pages.ServicesPage;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.assertj.core.api.Assertions.assertThat;

public class ServicesSteps {

    private final ServicesPage services;

    public ServicesSteps(ServicesPage services) {
        this.services = services;
    }

    @When("el usuario selecciona el servicio {string}")
    public void selectService(String service) {
        services.selectService(service);
    }

    @When("el usuario paga el servicio {string} desde {string}")
    public void pay(String service, String account) {
        services.selectService(service);
        services.selectAccount(account);
        services.submit();
    }

    @When("el usuario paga el servicio {string} desde {string} por {string}")
    public void payAmount(String service, String account, String amount) {
        services.selectService(service);
        services.fillAmount(amount);
        services.selectAccount(account);
        services.submit();
    }

    @Then("se muestra el detalle del servicio {string} de {string} con monto sugerido {string}")
    public void serviceDetail(String service, String company, String amount) {
        assertThat(services.details()).isVisible();
        assertThat(services.serviceName()).hasText(service);
        assertThat(services.company()).hasText(company);
        assertThat(services.amount()).hasValue(amount);
    }

    @Then("se muestra la confirmación del pago")
    public void paymentConfirmed() {
        assertThat(services.success()).containsText("¡Pago Finalizado con éxito!");
    }

    @Then("el usuario puede descargar el comprobante {string}")
    public void downloadReceipt(String filePrefix) {
        assertThat(services.downloadReceipt().suggestedFilename()).startsWith(filePrefix).endsWith(".pdf");
    }

    @Then("se muestra el error de pago {string}")
    public void errorIsShown(String message) {
        assertThat(services.error()).containsText(message);
    }
}
