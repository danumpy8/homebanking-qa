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

    @When("the user selects the service {string}")
    public void selectService(String service) {
        services.selectService(service);
    }

    @When("the user pays the service {string} from {string}")
    public void pay(String service, String account) {
        services.selectService(service);
        services.selectAccount(account);
        services.submit();
    }

    @When("the user pays the service {string} from {string} with amount {string}")
    public void payAmount(String service, String account, String amount) {
        services.selectService(service);
        services.fillAmount(amount);
        services.selectAccount(account);
        services.submit();
    }

    @Then("the details of the service {string} from {string} are displayed with suggested amount {string}")
    public void serviceDetail(String service, String company, String amount) {
        assertThat(services.details()).isVisible();
        assertThat(services.serviceName()).hasText(service);
        assertThat(services.company()).hasText(company);
        assertThat(services.amount()).hasValue(amount);
    }

    @Then("the payment confirmation is displayed")
    public void paymentConfirmed() {
        assertThat(services.success()).containsText("¡Pago Finalizado con éxito!");
    }

    @Then("the user can download the receipt {string}")
    public void downloadReceipt(String filePrefix) {
        assertThat(services.downloadReceipt().suggestedFilename()).startsWith(filePrefix).endsWith(".pdf");
    }

    @Then("the payment error {string} is displayed")
    public void errorIsShown(String message) {
        assertThat(services.error()).containsText(message);
    }
}
