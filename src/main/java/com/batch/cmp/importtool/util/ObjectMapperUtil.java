package com.iqvia.cmp.importtool.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Map;

import static com.iqvia.cmp.importtool.config.ElvisImportBatchConfig.objectMapper;

public class ObjectMapperUtil {

    public static <T> T parseJson(String json, Class<T> clazz) {
        try {
            if(StringUtils.isNotBlank(json)) {
                return objectMapper().readValue(json, clazz);
            }
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error parsing JSON<" + clazz.getName() + ">", e);
        }
        return null;
    }

    public static <T> List<T> parseJsonToList(String json, Class<T> clazz) {
        try {
            return objectMapper().readValue(json, objectMapper().getTypeFactory().constructCollectionType(List.class, clazz));
        } catch (Exception e) {
            throw new RuntimeException("Error parsing JSON to List<" + clazz.getName() + ">", e);
        }
    }

    public static <K, V> Map<K, V> parseJsonToMap(String json) {
        try {
            return objectMapper().readValue(json, new TypeReference<Map<K, V>>() {});
        } catch (Exception e) {
            throw new RuntimeException("Error parsing JSON to Map", e);
        }
    }

    public static String objectAsJsonString(Object json) {
        try {
            return objectMapper().writeValueAsString(json);
        } catch (Exception e) {
            throw new RuntimeException("Error parsing JSON to Map", e);
        }
    }


}
