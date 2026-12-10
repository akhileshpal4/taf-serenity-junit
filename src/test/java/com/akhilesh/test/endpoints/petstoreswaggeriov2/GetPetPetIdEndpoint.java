package com.akhilesh.test.endpoints.petstoreswaggeriov2;

import com.akhilesh.test.dataobjects.api.ApiTestContext;
import com.akhilesh.test.endpoints.common.AbstractEndpoint;
import com.akhilesh.test.endpoints.common.constants.KnownServices;
import com.akhilesh.test.endpoints.common.constants.RequestParameters;

import java.util.Map;

public class GetPetPetIdEndpoint extends AbstractEndpoint {

    public GetPetPetIdEndpoint(final ApiTestContext data) {
        super(data);
    }

    @Override
    public String getBasePath() {
        return "/pet/{petId}";
    }

    @Override
    public String getServiceName() {
        return KnownServices.PETSTORE_SWAGGER_IO_V2;
    }

    @Override
    public Map<String, String> getPathParameters() {
        return Map.of(
                RequestParameters.PET_ID.getName(), getData().getPetId()
        );
    }

    @Override
    public Map<String, String> getHeaders() {
        return Map.of(
                RequestParameters.ACCEPT.getName(), "application/json"
        );
    }
}
