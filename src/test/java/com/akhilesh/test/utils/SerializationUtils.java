package com.akhilesh.test.utils;

import com.akhilesh.test.utils.controllers.MethodInvoker;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.CollectionType;
import lombok.experimental.UtilityClass;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

/*
    Enhance the deserialization of custom and complex types
 */
@UtilityClass
public final class SerializationUtils {
    private static final ObjectMapper MAPPER = new ObjectMapper()
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

    public static <T> List<T> deserializeToListOrFail(String jsonString, Class<T> type) {
        if (type == null) {
            throw new IllegalArgumentException("Type must not be null");
        }
        if (StringUtils.isBlank(jsonString)) {
            return null;
        }
        List<T> resultList;
        try {
            CollectionType ct = MAPPER.getTypeFactory().constructCollectionType(List.class, type);
            resultList= MAPPER.readValue(jsonString, ct);
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to deserialize `%s` to List<%s> for type=".formatted(jsonString,type.getTypeName()) , e);
        }
        return resultList;
    }

    public static <T> List<T> deserializeToList(String jsonString, Class<T> type) {
        return MethodInvoker.invokeSafely(()->deserializeToListOrFail(jsonString,type));
    }

    public static <T> T deserializeToTypeOrFail(String jsonString, Class<T> type) {

        if (StringUtils.isBlank(jsonString)) {
           return null;
        }

        T result;
        try {
            result= MAPPER.readValue(jsonString, MAPPER.getTypeFactory().constructType(type));
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to deserialize `%s` for `%s` type".formatted(jsonString, type.getTypeName()), e);
        }
        return result;
    }

    public static <T> T deserializeToType(String jsonString, Class<T> type) {
        return MethodInvoker.invokeSafely(()->deserializeToTypeOrFail(jsonString,type));
    }

    public static <T> String serializeToString(T object) {
        if (object == null) {
            return StringUtils.EMPTY;
        }
        try {
            return MAPPER.writeValueAsString(object);
        } catch (JsonProcessingException e) {
            return null;
        }
    }

}
