package com.akhilesh.test.utils;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.LinkedHashMap;
import java.util.Map;

public class GridUtils {
    private static final Logger logger = LoggerFactory.getLogger(GridUtils.class);

    private GridUtils() {
    }

    public static Response getGridCurrentNodeDetails(String webdriverUrl) {
        String sessionId = DriverUtils.getCurrentSessionID();
        String baseUrl = webdriverUrl.endsWith("/") ? webdriverUrl.substring(0, webdriverUrl.length() - 1) : webdriverUrl;
        return RestAssured.given()
                .contentType("application/json")
                .body(Map.of("query", "{ session(id: \"" + sessionId + "\") { id nodeId nodeUri nodeUrl uri } }"))
                .post(baseUrl + "/se/grid/graphql");
    }

    public static Map<String, Object> readGridCurrentNodeDetails(Response response) {
        if (response == null || response.statusCode() >= 400) {
            logger.debug("Unable to read Grid node details: {}", response == null ? "no response" : response.statusCode());
            return Map.of();
        }

        try {
            Map<String, Object> root = response.jsonPath().getMap("$");
            Map<String, Object> flattened = new LinkedHashMap<>();
            flatten(root, flattened);
            if (!flattened.containsKey("nodeUri")) {
                Object nodeUrl = flattened.get("nodeUrl");
                if (nodeUrl != null) {
                    flattened.put("nodeUri", nodeUrl);
                } else if (flattened.get("uri") != null) {
                    flattened.put("nodeUri", flattened.get("uri"));
                }
            }
            return flattened;
        } catch (Exception exception) {
            logger.debug("Unable to parse Grid node details", exception);
            return Map.of();
        }
    }

    private static void flatten(Map<String, Object> source, Map<String, Object> destination) {
        source.forEach((key, value) -> {
            if (value instanceof Map<?, ?> nested) {
                Map<String, Object> nestedMap = new LinkedHashMap<>();
                nested.forEach((nestedKey, nestedValue) -> nestedMap.put(String.valueOf(nestedKey), nestedValue));
                flatten(nestedMap, destination);
            } else if (value != null) {
                destination.put(key, value);
            }
        });
    }
}
