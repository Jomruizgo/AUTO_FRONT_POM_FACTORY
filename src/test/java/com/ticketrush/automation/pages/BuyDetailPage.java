package com.ticketrush.automation.pages;

import net.serenitybdd.core.pages.PageObject;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class BuyDetailPage extends PageObject {

    @FindBy(id = "email")
    private WebElement emailField;

    @FindBy(css = "button[type='submit']")
    private WebElement purchaseButton;

    @FindBy(css = "[data-sonner-toast][data-type='error'] [data-title]")
    private WebElement errorToast;

    public BuyDetailPage(WebDriver driver) {
        super(driver);
    }

    public boolean isPurchaseFormVisible() {
        return emailField.isDisplayed();
    }

    public void clearEmail() {
        emailField.clear();
    }

    public void attemptPurchase() {
        purchaseButton.click();
    }

    public String getErrorMessage() {
        waitFor(errorToast).waitUntilVisible();
        return errorToast.getText();
    }
}
