package com.akhilesh.test.steps.ui.rahulshettyacademy;

import com.akhilesh.test.dataobjects.ui.UiTestContext;
import com.akhilesh.test.pages.rahulshettyacademy.GreenKartHomePage;
import net.serenitybdd.annotations.Step;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class GreenKartSteps {

    private GreenKartHomePage greenKartHomePage;

    @Step("Open the GreenKart home page")
    public void openGreenKartHomePage() {
        greenKartHomePage.open();
    }

    @Step("Add items to the cart")
    public void addItemsToCart(UiTestContext testContext) {
        Map<String, Integer> productQuantityMap = testContext.getProductQuantityMap();
        for (Map.Entry<String, Integer> entry : productQuantityMap.entrySet()) {
            String productName = entry.getKey();
            int quantity = entry.getValue();
            greenKartHomePage.addProductToCart(productName, quantity);
        }

    }

    @Step("Verify items in the checkout page")
    public void verifyItemsInCheckoutPage(UiTestContext testContext) {
        greenKartHomePage.clickOnCartIcon();
        greenKartHomePage.clickOnProceedToCheckout();
        Map<String, Integer> productQuantityMap = testContext.getProductQuantityMap();
        for (Map.Entry<String, Integer> entry : productQuantityMap.entrySet()) {
            String productName = entry.getKey();
            int expectedQuantity = entry.getValue();
            assertThat(greenKartHomePage.isProductInCheckoutPage(productName, expectedQuantity))
                    .as("Product %s with quantity %d is not present in the checkout page", productName, expectedQuantity)
                    .isTrue();
        }
    }

    @Step("Place order and verify confirmation message")
    public void placeOrderAndVerifyConfirmationMessage(UiTestContext testContext) {
        greenKartHomePage.clickOnPlaceOrder();
        greenKartHomePage.selectCountry(testContext.getCountry());
        greenKartHomePage.checkTermsAndConditions();
        greenKartHomePage.clickOnProceedButton();
        String confirmationMessage = greenKartHomePage.getOrderConfirmationMessage();
        System.out.println("Order Confirmation Message: " + confirmationMessage);
        assertThat(confirmationMessage)
                .as("Order confirmation message is not as expected")
                .isEqualTo(testContext.getExpectedConfirmationMessage());
    }
}
