package com.ticketrush.automation.pages;

import net.serenitybdd.core.pages.PageObject;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;

public class BuyPage extends PageObject {

    @FindBy(tagName = "h1")
    private WebElement pageHeader;

    @FindBy(xpath = "//a[contains(@href,'/buy/')"
                  + " and .//button[normalize-space()='Comprar tickets']]")
    private List<WebElement> availableEventLinks;

    public BuyPage(WebDriver driver) {
        super(driver);
    }

    public void openBuyPage() {
        openAt("/buy");
    }

    public boolean hasAvailableEvents() {
        return !availableEventLinks.isEmpty();
    }

    public void selectFirstAvailableEvent() {
        availableEventLinks.get(0).click();
    }
}
