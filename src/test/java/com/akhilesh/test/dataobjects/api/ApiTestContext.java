package com.akhilesh.test.dataobjects.api;

import com.akhilesh.test.dataobjects.common.BaseTestContext;
import com.akhilesh.test.endpoints.httpbinorg.httpmethods.responses.HttpMethodsResponse;
import com.akhilesh.test.endpoints.petstoreswaggeriov2.responses.ErrorResponse;
import com.akhilesh.test.endpoints.petstoreswaggeriov2.responses.PetPetIdResponse;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.restassured.http.Method;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ApiTestContext extends BaseTestContext {
    // API Test Data
    private Method httpMethod;
    private String petId;
    private int statusCode = 200;
    private String accept = "application/json";
    private String showEnv;

    // API Response
    private ErrorResponse expectedErrorResponse;
    private PetPetIdResponse expectedPetPetIdResponse;
    private HttpMethodsResponse expectedHttpMethodsResponse;
}
