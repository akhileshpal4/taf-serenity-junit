package com.akhilesh.test.pages.rahulshettyacademy;

import com.akhilesh.test.pages.BasePageObject;
import net.serenitybdd.annotations.DefaultUrl;
import net.serenitybdd.core.annotations.findby.FindBy;
import net.serenitybdd.core.pages.WebElementFacade;
import org.openqa.selenium.WebDriver;

@DefaultUrl("page:greenkart.base.url")
public class GreenKartHomePage extends BasePageObject {
    public GreenKartHomePage(WebDriver driver) {
        super(driver);
    }

    private final String productXpath = "//*[contains(text(),'%s')]/ancestor::div[@class='product']";
    private final String quantityInputXpath = productXpath + "//input[@type='number']";
    private final String addToCartButtonXpath = productXpath + "//button[contains(text(),'ADD TO CART')]";
    private final String checkoutProductNameXpath = "//p[@class='product-name' and contains(text(),'%s')]";
    private final String checkoutProductQuantityXpath = checkoutProductNameXpath + "/ancestor::tr//td/*[@class='quantity']";

    @FindBy(xpath = "//a[@class='cart-icon']")
    private WebElementFacade cartIcon;

    @FindBy(xpath = "//button[contains(text(),'PROCEED TO CHECKOUT')]")
    private WebElementFacade proceedToCheckoutButton;

    @FindBy(xpath = "//button[contains(text(),'Place Order')]")
    private WebElementFacade placeOrderButton;

    @FindBy(xpath = "//select[@style='width: 200px;']")
    private WebElementFacade countryDropdown;

    @FindBy(xpath = "//input[@type='checkbox']")
    private WebElementFacade termsAndConditionsCheckbox;

    @FindBy(xpath = "//button[contains(text(),'Proceed')]")
    private WebElementFacade proceedButton;

    @FindBy(xpath = "//div[@class='wrapperTwo']/span")
    private WebElementFacade orderConfirmationMessage;


    public void addProductToCart(String productName, int quantity) {
        String quantityInputLocator = String.format(quantityInputXpath, productName);
        String addToCartButtonLocator = String.format(addToCartButtonXpath, productName);

        // Set the quantity
        find(quantityInputLocator).clear();
        find(quantityInputLocator).sendKeys(String.valueOf(quantity));

        // Click on "ADD TO CART" button
        find(addToCartButtonLocator).click();
    }

    public void clickOnCartIcon() {
        cartIcon.click();
    }

    public void clickOnProceedToCheckout() {
        proceedToCheckoutButton.click();
    }

    public boolean isProductInCheckoutPage(String productName, int expectedQuantity) {
        String productNameLocator = String.format(checkoutProductNameXpath, productName);
        String productQuantityLocator = String.format(checkoutProductQuantityXpath, productName);

        boolean isProductPresent = find(productNameLocator).isPresent();
        if (!isProductPresent) {
            return false;
        }

        String actualQuantityText = find(productQuantityLocator).getText();
        int actualQuantity = Integer.parseInt(actualQuantityText);

        return actualQuantity == expectedQuantity;
    }

    public void clickOnPlaceOrder() {
        placeOrderButton.click();
    }

    public void selectCountry(String country) {
        countryDropdown.selectByVisibleText(country);
    }

    public void checkTermsAndConditions() {
        termsAndConditionsCheckbox.click();
    }

    public void clickOnProceedButton() {
        proceedButton.click();
    }

    public String getOrderConfirmationMessage() {
        return orderConfirmationMessage.getText();
    }

}
