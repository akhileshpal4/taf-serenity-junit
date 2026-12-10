package com.akhilesh.test.steps.api;

import com.akhilesh.test.dataobjects.api.ApiTestContext;
import com.akhilesh.test.endpoints.common.AbstractEndpoint;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import lombok.extern.slf4j.Slf4j;
import net.serenitybdd.annotations.Step;
import net.serenitybdd.core.Serenity;

import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;

@Slf4j
public class BaseApiSteps {

    public Response sendGetRequest(AbstractEndpoint endpoint) {
        Serenity.recordReportData().withTitle("Get Request with URI").andContents(
                "URL: %s \n PathParameter: %s".formatted(endpoint.getUrl(), endpoint.getPathParameters())
        );
        Serenity.recordReportData().withTitle("Parameters:").andContents(endpoint.getQueryParameters().toString());

        RequestSpecification specification = AuthenticationSteps.getAuthenticatedRequest()
                .urlEncodingEnabled(false)
                .headers(endpoint.getHeaders())
                .pathParams(endpoint.getPathParameters())
                .queryParams(endpoint.getQueryParameters());

        return specification.get(endpoint.getUrl()).prettyPeek();
    }

    public <T> Response sendPostRequest(AbstractEndpoint endpoint, T requestModel) {
        Serenity.recordReportData().withTitle("Post Request with URI").andContents(
                "URL: %s".formatted(endpoint.getUrl())
        );
        Serenity.recordReportData().withTitle("Body:").andContents(requestModel.toString());

        RequestSpecification specification = AuthenticationSteps.getAuthenticatedRequest()
                .urlEncodingEnabled(false)
                .headers(endpoint.getHeaders())
                .pathParams(endpoint.getPathParameters())
                .queryParams(endpoint.getQueryParameters())
                .body(requestModel);

        return specification.post(endpoint.getUrl()).prettyPeek();
    }

    public <T> Response sendPutRequest(AbstractEndpoint endpoint, T requestModel) {
        Serenity.recordReportData().withTitle("Post Request with URI").andContents(
                "URL: %s".formatted(endpoint.getUrl())
        );
        Serenity.recordReportData().withTitle("Body:").andContents(requestModel.toString());

        RequestSpecification specification = AuthenticationSteps.getAuthenticatedRequest()
                .urlEncodingEnabled(false)
                .headers(endpoint.getHeaders())
                .pathParams(endpoint.getPathParameters())
                .queryParams(endpoint.getQueryParameters())
                .body(requestModel);

        return specification.put(endpoint.getUrl()).prettyPeek();
    }

    public Response sendDeleteRequest(AbstractEndpoint endpoint) {
        Serenity.recordReportData().withTitle("Get Request with URI").andContents(
                "URL: %s \n PathParameter: %s".formatted(endpoint.getUrl(), endpoint.getPathParameters())
        );
        Serenity.recordReportData().withTitle("Parameters:").andContents(endpoint.getQueryParameters().toString());

        RequestSpecification specification = AuthenticationSteps.getAuthenticatedRequest()
                .urlEncodingEnabled(false)
                .headers(endpoint.getHeaders())
                .pathParams(endpoint.getPathParameters())
                .queryParams(endpoint.getQueryParameters());

        return specification.delete(endpoint.getUrl()).prettyPeek();
    }

    public <T> Response sendRequest(ApiTestContext testContext, AbstractEndpoint endpoint, T requestModel) {
        return switch (testContext.getHttpMethod()) {
            case GET -> sendGetRequest(endpoint);
            case POST -> sendPostRequest(endpoint, requestModel);
            case PUT -> sendPutRequest(endpoint, requestModel);
            case DELETE -> sendDeleteRequest(endpoint);
            default -> throw new IllegalArgumentException("invalid http method:" + testContext.getHttpMethod());
        };
    }

    @Step("Verify the response code is :{1}")
    public void verifyResponseCode(Response response, int code) {
        final int statusCode = response.getStatusCode();
        log.info("status code is:" + statusCode);
        assertThat(statusCode).as("Response code is not correct").isEqualTo(code);

    }

    /**
     * Checks whether the actual response contains the expected parts, recursively comparing
     * primitive values, lists, maps, and custom objects.
     *
     * @param actualResponse       the actual response object to validate
     * @param expectedResponsePart the expected response part to compare against
     * @return whether the actual response contains the expected parts
     */
    @Step("Checking if the response contains expected content")
    public Boolean doesResponseContainExpectedParts(Object actualResponse, Object expectedResponsePart) {
        if (expectedResponsePart == null) {
            return actualResponse == null;
        }
        if (actualResponse == null) {
            return false;
        }

        Class<?> clazz = expectedResponsePart.getClass();

        if (List.class.isAssignableFrom(clazz)) {
            assertThat(actualResponse).as("The response is not as expected!").isInstanceOf(List.class);
            return doesListContainExpectedParts((List<?>) actualResponse, (List<?>) expectedResponsePart);
        }

        if (Map.class.isAssignableFrom(clazz)) {
            assertThat(actualResponse).as("The response is not as expected!").isInstanceOf(Map.class);
            return doesMapContainExpectedParts((Map<?, ?>) actualResponse, (Map<?, ?>) expectedResponsePart);
        }

        if (isPrimitiveOrWrapper(clazz)) {
            return Objects.equals(expectedResponsePart, actualResponse);
        }

        if (!clazz.isInstance(actualResponse)) {
            return false;
        }

        return Arrays.stream(clazz.getDeclaredFields())
                .filter(field -> !Modifier.isStatic(field.getModifiers()) && !field.isSynthetic())
                .peek(field -> field.setAccessible(true))
                .allMatch(field -> {
                    try {
                        Object expectedValue = field.get(expectedResponsePart);
                        Object actualValue = field.get(actualResponse);
                        return doesResponseContainExpectedParts(actualValue, expectedValue);
                    } catch (IllegalAccessException e) {
                        throw new RuntimeException(e);
                    }
                });
    }

    private boolean doesListContainExpectedParts(List<?> actualList, List<?> expectedList) {
        if (expectedList.size() > actualList.size()) {
            return false;
        }

        int[] matchedExpectedIndices = new int[actualList.size()];
        Arrays.fill(matchedExpectedIndices, -1);
        for (int expectedIndex = 0; expectedIndex < expectedList.size(); expectedIndex++) {
            if (!matchListItem(expectedIndex, actualList, expectedList, matchedExpectedIndices,
                    new boolean[actualList.size()])) {
                return false;
            }
        }
        return true;
    }

    private boolean matchListItem(int expectedIndex, List<?> actualList, List<?> expectedList,
                                  int[] matchedExpectedIndices, boolean[] visitedActualIndices) {
        for (int actualIndex = 0; actualIndex < actualList.size(); actualIndex++) {
            if (visitedActualIndices[actualIndex]
                    || !doesResponseContainExpectedParts(actualList.get(actualIndex), expectedList.get(expectedIndex))) {
                continue;
            }

            visitedActualIndices[actualIndex] = true;
            if (matchedExpectedIndices[actualIndex] == -1
                    || matchListItem(matchedExpectedIndices[actualIndex], actualList, expectedList,
                    matchedExpectedIndices, visitedActualIndices)) {
                matchedExpectedIndices[actualIndex] = expectedIndex;
                return true;
            }
        }
        return false;
    }

    private boolean doesMapContainExpectedParts(Map<?, ?> actualMap, Map<?, ?> expectedMap) {
        return expectedMap.entrySet().stream().allMatch(entry ->
                actualMap.containsKey(entry.getKey())
                        && doesResponseContainExpectedParts(actualMap.get(entry.getKey()), entry.getValue()));
    }

    private boolean isPrimitiveOrWrapper(Class<?> type) {
        return type.isPrimitive()
                || type.isEnum()
                || type == String.class
                || Number.class.isAssignableFrom(type)
                || type == Boolean.class
                || type == Character.class;
    }

}
