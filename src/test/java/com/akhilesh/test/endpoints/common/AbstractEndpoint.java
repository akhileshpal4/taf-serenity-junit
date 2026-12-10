package com.akhilesh.test.endpoints.common;

import com.akhilesh.test.dataobjects.api.ApiTestContext;
import com.akhilesh.test.utils.AppEnvironmentUtils;
import io.restassured.http.Method;
import lombok.Getter;
import lombok.NonNull;
import net.serenitybdd.model.environment.EnvironmentSpecificConfiguration;
import org.apache.commons.lang3.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Getter
public abstract class AbstractEndpoint {
    private final ApiTestContext data;

    public AbstractEndpoint(final ApiTestContext data) {
        this.data = data;
    }

    public AbstractEndpoint(final ApiTestContext data, Method httpMethod) {
        this(data);
        if (data.getHttpMethod() == null) {
            data.setHttpMethod(httpMethod);
        }
    }

    public String getBaseUri() {
        String propName = "%s.base-uri".formatted(this.getServiceName());
        return EnvironmentSpecificConfiguration.from(AppEnvironmentUtils.getEnvVariable()).getProperty(propName);
    }

    @NonNull
    public String getUrl() {
        return "%s/%s".formatted(getBaseUri().replaceAll("/$", StringUtils.EMPTY),
                getBasePath().replaceAll("^/", StringUtils.EMPTY));
    }

    public Map<String, List<String>> getQueryParameters() {
        return Collections.emptyMap();
    }

    public Map<String, String> getPathParameters() {
        return Collections.emptyMap();
    }

    public Map<String, String> getHeaders() {
        return Collections.emptyMap();
    }

    public abstract String getBasePath();

    public abstract String getServiceName();

    @Override
    public String toString() {
        final String operation = (data != null && data.getHttpMethod() != null)
                ? data.getHttpMethod().name() : "UNDEF";
        return "%s | %s %s".formatted(this.getServiceName(), operation, this.getBasePath());
    }
}
