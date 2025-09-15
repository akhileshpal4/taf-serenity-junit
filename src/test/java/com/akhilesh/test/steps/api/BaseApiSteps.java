package com.akhilesh.test.steps.api;

import com.akhilesh.test.dataobjects.api.ApiTestContext;
import com.akhilesh.test.endpoints.AbstractEndpoint;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import lombok.extern.slf4j.Slf4j;
import net.serenitybdd.annotations.Step;

import static org.assertj.core.api.Assertions.assertThat;

@Slf4j
public class BaseApiSteps {

    public Response sendGetRequest(AbstractEndpoint endpoint){
        RequestSpecification specification=AuthenticationSteps.getAuthenticatedRequest()
                .urlEncodingEnabled(false)
                .headers(endpoint.getHeaders())
                .pathParams(endpoint.getPathParameters())
                .queryParams(endpoint.getQueryParameters());

        return specification.get(endpoint.getUrl()).prettyPeek();
    }

    public <T> Response sendPostRequest(AbstractEndpoint endpoint,T requestModel){
        RequestSpecification specification=AuthenticationSteps.getAuthenticatedRequest()
                .urlEncodingEnabled(false)
                .headers(endpoint.getHeaders())
                .pathParams(endpoint.getPathParameters())
                .queryParams(endpoint.getQueryParameters())
                .body(requestModel);

        return specification.post(endpoint.getUrl()).prettyPeek();
    }

    public <T> Response sendPutRequest(AbstractEndpoint endpoint,T requestModel){
        RequestSpecification specification=AuthenticationSteps.getAuthenticatedRequest()
                .urlEncodingEnabled(false)
                .headers(endpoint.getHeaders())
                .pathParams(endpoint.getPathParameters())
                .queryParams(endpoint.getQueryParameters())
                .body(requestModel);

        return specification.put(endpoint.getUrl()).prettyPeek();
    }

    public Response sendDeleteRequest(AbstractEndpoint endpoint){
        RequestSpecification specification=AuthenticationSteps.getAuthenticatedRequest()
                .urlEncodingEnabled(false)
                .headers(endpoint.getHeaders())
                .pathParams(endpoint.getPathParameters())
                .queryParams(endpoint.getQueryParameters());

        return specification.delete(endpoint.getUrl()).prettyPeek();
    }

    public <T> Response sendRequest(ApiTestContext testContext,AbstractEndpoint endpoint,T requestModel){
        return switch (testContext.getHttpMethod()){
            case GET -> sendGetRequest(endpoint);
            case POST -> sendPostRequest(endpoint,requestModel);
            case PUT -> sendPutRequest(endpoint,requestModel);
            case DELETE -> sendDeleteRequest(endpoint);
            default -> throw new IllegalArgumentException("invalid http method:"+testContext.getHttpMethod());
        };
    }

    @Step("Verify the response code is :{1}")
    public void verifyResponseCode(Response response,int code){
        final int statusCode=response.getStatusCode();
        log.info("status code is:"+statusCode);
        assertThat(statusCode).as("Response code is not correct").isEqualTo(code);

    }

}
