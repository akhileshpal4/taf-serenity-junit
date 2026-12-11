package com.akhilesh.test.endpoints.httpbinorg.httpmethods;

import com.akhilesh.test.dataobjects.api.ApiTestContext;
import com.akhilesh.test.endpoints.common.AbstractEndpoint;
import com.akhilesh.test.endpoints.common.constants.KnownServices;
import com.akhilesh.test.endpoints.common.constants.RequestParameters;

import java.util.Map;

public class DeleteEndpoints extends AbstractEndpoint {

    public DeleteEndpoints(ApiTestContext data) {
        super(data);
    }

    @Override
    public String getBasePath() {
        return "/delete";
    }

    @Override
    public String getServiceName() {
        return KnownServices.HTTP_BIN_ORG;
    }

    @Override
    public Map<String, String> getHeaders() {
        return Map.of(
                RequestParameters.ACCEPT.getName(), getData().getAccept()
        );
    }
}
