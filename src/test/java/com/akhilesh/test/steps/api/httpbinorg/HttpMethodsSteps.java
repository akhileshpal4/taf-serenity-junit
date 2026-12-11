package com.akhilesh.test.steps.api.httpbinorg;

import com.akhilesh.test.dataobjects.api.ApiTestContext;
import com.akhilesh.test.endpoints.httpbinorg.httpmethods.responses.HttpMethodsResponse;
import com.akhilesh.test.steps.api.BaseApiSteps;
import io.restassured.response.Response;

import static org.assertj.core.api.Assertions.assertThat;

public class HttpMethodsSteps extends BaseApiSteps {

    public void verifyPositiveScenarioForHttpMethodsApi(ApiTestContext testContext, Response response) {
        verifyResponseCode(response, testContext.getStatusCode());
        HttpMethodsResponse httpMethodsResponseActual = response.body().as(HttpMethodsResponse.class);
        assertThat(doesResponseContainExpectedParts(httpMethodsResponseActual,
                testContext.getExpectedHttpMethodsResponse()))
                .as("Http method response did not match")
                .isTrue();
    }
}
