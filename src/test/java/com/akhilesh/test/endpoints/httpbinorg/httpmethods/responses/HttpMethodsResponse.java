package com.akhilesh.test.endpoints.httpbinorg.httpmethods.responses;

import com.akhilesh.test.endpoints.httpbinorg.httpmethods.responses.httpmethodsmodel.Args;
import com.akhilesh.test.endpoints.httpbinorg.httpmethods.responses.httpmethodsmodel.Headers;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class HttpMethodsResponse {
    Args args;
    Headers headers;
    String method;
    String origin;
    String url;
}
