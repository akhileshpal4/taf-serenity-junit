package com.akhilesh.test.steps.api.petstoreswaggeriov2;

import com.akhilesh.test.dataobjects.api.ApiTestContext;
import com.akhilesh.test.endpoints.petstoreswaggeriov2.responses.ErrorResponse;
import com.akhilesh.test.endpoints.petstoreswaggeriov2.responses.PetPetIdResponse;
import com.akhilesh.test.steps.api.BaseApiSteps;
import io.restassured.response.Response;

import static org.assertj.core.api.Assertions.assertThat;

public class PetPetIdSteps extends BaseApiSteps {

    public void verifyPositiveScenarioForPetPetIdApi(ApiTestContext testContext,Response response){
        verifyResponseCode(response,testContext.getStatusCode());
        PetPetIdResponse petPetIdResponse=response.body().as(PetPetIdResponse.class);
        assertThat(petPetIdResponse.getId())
                .as("Id did not match")
                .isEqualTo(testContext.getExpectedPetPetIdResponse().getId());
    }

    public void verifyNegativeScenarioForPetPetIdApi(ApiTestContext testContext,Response response){
        verifyResponseCode(response,testContext.getStatusCode());
        ErrorResponse errorResponse=response.body().as(ErrorResponse.class);
        assertThat(errorResponse)
                .as("Error response did not match")
                .isEqualTo(testContext.getExpectedErrorResponse());
    }
}
