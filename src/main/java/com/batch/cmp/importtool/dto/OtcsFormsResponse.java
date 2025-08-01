package com.iqvia.cmp.importtool.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.ToString;

import java.util.List;
import java.util.Map;

@Data
@ToString
@JsonIgnoreProperties(ignoreUnknown = true)
public class OtcsFormsResponse {
    List<Forms> forms;

    @Data
    @ToString
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Forms {
        Options options;
        Schema schema;


        @Data
        @ToString
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class Options {
            Map<String, Category> fields;

                @Data
                @ToString
                @JsonIgnoreProperties(ignoreUnknown = true)
                public static class Category {
                    boolean hidden;
                    boolean hideInitValidationError;
                    String label;
                    boolean readonly;
                    String type;
                }

        }

        @Data
        @ToString
        @JsonIgnoreProperties(ignoreUnknown = true)
        public class Schema {
            Map<String, Object> data;
        }
    }
}