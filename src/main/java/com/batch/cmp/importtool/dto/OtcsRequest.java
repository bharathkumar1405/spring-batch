package com.iqvia.cmp.importtool.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.File;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OtcsRequest {

    private File file;
    private String type;

    @SuppressWarnings("java:S116")
    private String parent_id;
    private String name;
    private Roles roles;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Roles {
        Map<String,String> categories;
    }
}
