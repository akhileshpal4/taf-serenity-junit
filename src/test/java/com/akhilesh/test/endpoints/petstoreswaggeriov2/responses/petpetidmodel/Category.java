package com.akhilesh.test.endpoints.petstoreswaggeriov2.responses.petpetidmodel;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Category {
    private Integer id;
    private String name;
}
