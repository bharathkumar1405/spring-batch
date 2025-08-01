package com.iqvia.cmp.importtool.dto;

import lombok.Data;

@Data
public class JsonMetadataMappingDTO {

    private String sourceAttribute;
    private String destAttributeId;
    private String destAttributeName;
    private String categoryId;
    private String otcsObjectId;
}
