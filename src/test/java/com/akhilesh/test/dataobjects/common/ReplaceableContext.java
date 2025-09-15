package com.akhilesh.test.dataobjects.common;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public final class ReplaceableContext {
    private Map<String,String> tokenDefinition;
}
