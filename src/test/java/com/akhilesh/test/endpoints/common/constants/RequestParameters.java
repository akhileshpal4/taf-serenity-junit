package com.akhilesh.test.endpoints.common.constants;

import lombok.Getter;

@Getter
public enum RequestParameters {

    ACCEPT("accept"),
    PET_ID("petId"),
    SHOW_ENV("show_env");

    private final String name;

    RequestParameters(String name) {
        this.name = name;
    }
}
