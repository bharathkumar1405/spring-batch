package com.iqvia.cmp.importtool.vo;

import com.iqvia.cmp.importtool.request.JobInput;
import com.iqvia.cmp.importtool.response.JobOutput;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Map;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MigrationJobRequestItem implements JobInput, JobOutput,Serializable {
    private String sourceFilePath;
    private String documentTitle;
    private String filename;
    private String version;
    private String otcsParentId;
    private Map<String, String> attributes;
    private String otcsObjectId;
}
