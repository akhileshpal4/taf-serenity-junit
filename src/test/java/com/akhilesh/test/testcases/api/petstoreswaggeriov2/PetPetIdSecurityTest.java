package com.akhilesh.test.testcases.api.petstoreswaggeriov2;

import com.akhilesh.test.dataobjects.api.ApiTestContext;
import com.akhilesh.test.endpoints.common.AbstractEndpoint;
import com.akhilesh.test.endpoints.petstoreswaggeriov2.GetPetPetIdEndpoint;
import com.akhilesh.test.steps.api.petstoreswaggeriov2.PetPetIdSteps;
import com.akhilesh.test.testcases.api.BaseApiTest;
import io.restassured.response.Response;
import net.serenitybdd.annotations.Steps;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class PetPetIdSecurityTest extends BaseApiTest {
    @Steps
    private PetPetIdSteps petPetIdSteps;

    @Override
    protected AbstractEndpoint getEndpointUnderTest() {
        return new GetPetPetIdEndpoint(null);
    }

    @ParameterizedTest
    @MethodSource(TEST_DATA_SOURCE)
    @DisplayName("Verify non functional and security scenario of get Pet by petId API")
    public void verifyPetPetIdSecurityScenario(ApiTestContext testContext) {
        Response response = petPetIdSteps.sendRequest(testContext, new GetPetPetIdEndpoint(testContext), StringUtils.EMPTY);
        petPetIdSteps.verifyResponseCode(response, testContext.getStatusCode());
    }

    @Override
    protected Stream<Arguments> loadTestData() {
        return super.loadTestData();
    }
}
