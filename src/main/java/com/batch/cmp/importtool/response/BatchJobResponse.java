package com.iqvia.cmp.importtool.response;

import lombok.Data;

import java.util.List;

@Data
public class BatchJobResponse {
    private String jobId;
    private String jobName;
    private List<String> success;
    private List<String> failure;
    private List<String> failedIn;
    private List<String> errorMessage;
    private List<String> errorDetails;
}
