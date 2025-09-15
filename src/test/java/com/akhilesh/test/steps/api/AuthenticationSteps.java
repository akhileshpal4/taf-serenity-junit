package com.akhilesh.test.steps.api;

import com.akhilesh.test.utils.AppEnvironmentUtils;
import io.restassured.RestAssured;
import io.restassured.config.ConnectionConfig;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import lombok.extern.slf4j.Slf4j;
import net.serenitybdd.model.environment.EnvironmentSpecificConfiguration;
import net.serenitybdd.rest.SerenityRest;
import org.apache.http.params.CoreConnectionPNames;


@Slf4j
public class AuthenticationSteps {

    private final static RestAssuredConfig config = RestAssured.config()
            .connectionConfig(ConnectionConfig.connectionConfig())
            .httpClient(HttpClientConfig.httpClientConfig()
                    .setParam(CoreConnectionPNames.CONNECTION_TIMEOUT, Integer.valueOf(
                            EnvironmentSpecificConfiguration.from(AppEnvironmentUtils.getEnvVariable())
                                    .getProperty("restassured.connection.timeout")))
                    .setParam(CoreConnectionPNames.SO_TIMEOUT, Integer.valueOf(
                            EnvironmentSpecificConfiguration.from(AppEnvironmentUtils.getEnvVariable())
                                    .getProperty("restassured.socket.timeout")
                    )));

    public static RequestSpecification getAuthenticatedRequest(){
        return SerenityRest.given()
                .accept(ContentType.JSON).contentType(ContentType.JSON)
                .config(config).relaxedHTTPSValidation();
    }
}
