package com.akhilesh.test.endpoints.httpbinorg.httpmethods.responses.httpmethodsmodel;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Args {
    String show_env;
}
