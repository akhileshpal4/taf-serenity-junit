package com.akhilesh.test.testcases.api.httpbinorg.httpmethods;

import com.akhilesh.test.dataobjects.api.ApiTestContext;
import com.akhilesh.test.endpoints.common.AbstractEndpoint;
import com.akhilesh.test.endpoints.httpbinorg.httpmethods.DeleteEndpoints;
import com.akhilesh.test.steps.api.httpbinorg.HttpMethodsSteps;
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
public class DeleteFuncTest extends BaseApiTest {

    @Steps
    private HttpMethodsSteps httpMethodsSteps;

    @Override
    protected AbstractEndpoint getEndpointUnderTest() {
        return new DeleteEndpoints(null);
    }

    @ParameterizedTest
    @MethodSource(TEST_DS_POSITIVE)
    @DisplayName("Verify functional positive scenario of delete http method of httpbin API")
    public void verifyPetPetIdPositiveScenario(ApiTestContext testContext) {
        Response response = httpMethodsSteps.sendDeleteRequest(new DeleteEndpoints(testContext));
        httpMethodsSteps.verifyPositiveScenarioForHttpMethodsApi(testContext, response);
    }

    @Override
    protected Stream<Arguments> loadTestDataPositive() {
        return super.loadTestDataPositive();
    }

}
