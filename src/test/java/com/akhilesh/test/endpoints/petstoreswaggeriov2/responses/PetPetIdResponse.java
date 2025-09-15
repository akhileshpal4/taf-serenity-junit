package com.akhilesh.test.endpoints.petstoreswaggeriov2.responses;

import com.akhilesh.test.endpoints.petstoreswaggeriov2.responses.petpetidmodel.Category;
import com.akhilesh.test.endpoints.petstoreswaggeriov2.responses.petpetidmodel.Tag;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class PetPetIdResponse {
    private Integer id;
    private Category category;
    private String name;
    private List<String> photoUrls;
    private List<Tag> tags;
    private String status;
}
