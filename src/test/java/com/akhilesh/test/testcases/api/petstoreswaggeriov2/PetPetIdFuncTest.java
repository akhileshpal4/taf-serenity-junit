package com.akhilesh.test.testcases.api.petstoreswaggeriov2;

import com.akhilesh.test.dataobjects.api.ApiTestContext;
import com.akhilesh.test.endpoints.common.AbstractEndpoint;
import com.akhilesh.test.endpoints.petstoreswaggeriov2.GetPetPetIdEndpoint;
import com.akhilesh.test.steps.api.petstoreswaggeriov2.PetPetIdSteps;
import com.akhilesh.test.testcases.api.BaseApiTest;
import io.restassured.response.Response;
import net.serenitybdd.annotations.Steps;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class PetPetIdFuncTest extends BaseApiTest {

    @Steps
    private PetPetIdSteps petPetIdSteps;

    @Override
    protected AbstractEndpoint getEndpointUnderTest() {
        return new GetPetPetIdEndpoint(null);
    }

    @ParameterizedTest
    @MethodSource(TEST_DS_POSITIVE)
    @DisplayName("Verify functional positiver scenario of get Pet by petId API")
    public void verifyPetPetIdPositiveScenario(ApiTestContext testContext) {
        Response response = petPetIdSteps.sendGetRequest(new GetPetPetIdEndpoint(testContext));
        petPetIdSteps.verifyPositiveScenarioForPetPetIdApi(testContext, response);
    }

    @ParameterizedTest
    @MethodSource(TEST_DS_NEGATIVE)
    @DisplayName("Verify functional positiver scenario of get Pet by petId API")
    public void verifyPetPetIdNegativeScenario(ApiTestContext testContext) {
        Response response = petPetIdSteps.sendGetRequest(new GetPetPetIdEndpoint(testContext));
        petPetIdSteps.verifyNegativeScenarioForPetPetIdApi(testContext, response);
    }

    @Override
    protected Stream<Arguments> loadTestDataNegative() {
        return super.loadTestDataNegative();
    }

    @Override
    protected Stream<Arguments> loadTestDataPositive() {
        return super.loadTestDataPositive();
    }
}
