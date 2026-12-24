package com.homebanking.steps;

import com.homebanking.pages.TransferPage;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class TransferSteps {

    private static final String OWN_ACCOUNTS = "Entre mis cuentas";

    private final TransferPage transfer;

    public TransferSteps(TransferPage transfer) {
        this.transfer = transfer;
    }

    @When("the user submits a transfer {string} from {string} to {string} of {string}")
    public void fillTransfer(String type, String source, String destination, String amount) {
        transfer.selectType(type);
        transfer.selectSource(source);
        if (OWN_ACCOUNTS.equals(type)) {
            transfer.selectOwnDestination(destination);
        } else {
            transfer.fillThirdPartyDestination(destination);
        }
        transfer.fillAmount(amount);
        transfer.submit();
    }

    @Then("the confirmation summary includes {string}")
    public void summaryContains(String text) {
        assertThat(transfer.modalBody()).containsText(text);
    }

    @Then("the transfer error {string} is displayed")
    public void errorIsShown(String message) {
        assertThat(transfer.error()).containsText(message);
    }
}
