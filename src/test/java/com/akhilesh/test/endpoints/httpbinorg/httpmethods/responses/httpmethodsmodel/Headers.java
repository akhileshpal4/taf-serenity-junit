package com.akhilesh.test.endpoints.httpbinorg.httpmethods.responses.httpmethodsmodel;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Headers {
    String accept;
    String accept_Encoding;
    String accept_Language;
    String host;
    String priority;
}
