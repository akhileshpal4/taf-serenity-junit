package com.akhilesh.test.endpoints.common;

import lombok.Getter;

@Getter
public enum RequestParameters {

    ACCEPT("accept"),
    PET_ID("petId");

    private final String name;

    RequestParameters(String name){
        this.name=name;
    }
}
