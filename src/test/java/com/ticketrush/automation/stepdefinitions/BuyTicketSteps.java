package com.ticketrush.automation.stepdefinitions;

import com.ticketrush.automation.pages.BuyDetailPage;
import com.ticketrush.automation.pages.BuyPage;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import net.serenitybdd.core.Serenity;
import org.openqa.selenium.WebDriver;

import static org.assertj.core.api.Assertions.assertThat;

public class BuyTicketSteps {

    private BuyPage buyPage;
    private BuyDetailPage buyDetailPage;

    @Before
    public void setUp() {
        WebDriver driver = Serenity.getWebdriverManager().getWebdriver();
        buyPage = new BuyPage(driver);
        buyDetailPage = new BuyDetailPage(driver);
    }

    @Given("the buyer is on the ticket purchase page")
    public void buyerIsOnTicketPurchasePage() {
        buyPage.openBuyPage();
    }

    @When("the buyer selects an available event")
    public void buyerSelectsAvailableEvent() {
        buyPage.selectFirstAvailableEvent();
    }

    @Then("the purchase form is displayed")
    public void purchaseFormIsDisplayed() {
        assertThat(buyDetailPage.isPurchaseFormVisible()).isTrue();
    }

    @Given("the buyer is on the purchase form of an available event")
    public void buyerIsOnPurchaseForm() {
        buyPage.openBuyPage();
        buyPage.selectFirstAvailableEvent();
    }

    @When("the buyer attempts to purchase without entering an email")
    public void buyerAttemptsPurchaseWithoutEmail() {
        buyDetailPage.clearEmail();
        buyDetailPage.attemptPurchase();
    }

    @Then("the system notifies that the email is required")
    public void systemNotifiesEmailRequired() {
        assertThat(buyDetailPage.getErrorMessage())
            .isEqualTo("El email es requerido");
    }
}
