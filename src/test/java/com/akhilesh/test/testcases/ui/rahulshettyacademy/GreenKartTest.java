package com.akhilesh.test.testcases.ui.rahulshettyacademy;

import com.akhilesh.test.dataobjects.ui.UiTestContext;
import com.akhilesh.test.steps.ui.rahulshettyacademy.GreenKartSteps;
import com.akhilesh.test.testcases.ui.BaseUiTest;
import net.serenitybdd.annotations.Steps;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class GreenKartTest extends BaseUiTest {

    @Steps
    private GreenKartSteps greenKartSteps;

    @ParameterizedTest
    @MethodSource(TEST_DATA_SOURCE)
    @DisplayName("Verify that the user can add items to the cart and proceed to checkout")
    public void addItemsToCartAndCheckoutTest(UiTestContext testContext) {
        greenKartSteps.openGreenKartHomePage();
        greenKartSteps.addItemsToCart(testContext);
        greenKartSteps.verifyItemsInCheckoutPage(testContext);
        greenKartSteps.placeOrderAndVerifyConfirmationMessage(testContext);
    }

    @Override
    protected Stream<Arguments> loadTestData() {
        return super.loadTestData();
    }
}
