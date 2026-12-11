package com.akhilesh.test.endpoints.httpbinorg.httpmethods;

import com.akhilesh.test.dataobjects.api.ApiTestContext;
import com.akhilesh.test.endpoints.common.AbstractEndpoint;
import com.akhilesh.test.endpoints.common.constants.KnownServices;
import com.akhilesh.test.endpoints.common.constants.RequestParameters;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public class GetEndpoints extends AbstractEndpoint {

    public GetEndpoints(ApiTestContext data) {
        super(data);
    }

    @Override
    public String getBasePath() {
        return "/get";
    }

    @Override
    public String getServiceName() {
        return KnownServices.HTTP_BIN_ORG;
    }

    @Override
    public Map<String, List<String>> getQueryParameters() {
        return Map.of(
                RequestParameters.SHOW_ENV.getName(), Collections.singletonList(getData().getShowEnv())
        );
    }

    @Override
    public Map<String, String> getHeaders() {
        return Map.of(
                RequestParameters.ACCEPT.getName(), getData().getAccept()
        );
    }
}
