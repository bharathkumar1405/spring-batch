package com.iqvia.cmp.importtool.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.iqvia.cmp.importtool.request.JobReconciliationRecordsRequest;
import com.iqvia.cmp.importtool.vo.MigrationJobRequestItem;
import com.iqvia.cmp.importtool.vo.ScheduledMigrationJobsVO;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.scope.context.StepContext;
import org.springframework.batch.core.scope.context.StepSynchronizationManager;

import java.util.Map;

import static com.iqvia.cmp.importtool.config.ElvisImportBatchConfig.objectMapper;
import static com.iqvia.cmp.importtool.util.Constants.JOB_PARAMETERS;
import static com.iqvia.cmp.importtool.util.ObjectMapperUtil.parseJson;

public class MigrationJobUtil {

    public static ScheduledMigrationJobsVO getJobRequestParameters(){
        JobParameters job = getJobParams();
        try {
            return objectMapper().readValue(job.getString(JOB_PARAMETERS), ScheduledMigrationJobsVO.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
    public static JobParameters getJobParams(){
        StepContext context= StepSynchronizationManager.getContext();
        StepExecution stepExecution = null;
        JobParameters jobParameters = new JobParameters();
        if(context !=null) { stepExecution = context.getStepExecution(); }
        if(stepExecution !=null) {	jobParameters =stepExecution.getJobParameters();}
        return jobParameters;
    }
    
    public static Integer stringToInteger(String value) {
    	if (value == null || value.equalsIgnoreCase("null"))
    		return -1;
    	return Integer.parseInt(value);
    }

    public static ScheduledMigrationJobsVO getScheduledMigrationJobsVO() {
        StepContext stepExecution= StepSynchronizationManager.getContext();
        Map<String, Object> jobParameters = null;
        String jobParams = "";
        if(stepExecution !=null) {	jobParameters =  stepExecution.getJobParameters();}
        if(jobParameters !=null) { jobParams = jobParameters.getOrDefault(JOB_PARAMETERS,null).toString();}
        return parseJson(jobParams, ScheduledMigrationJobsVO.class);
    }

    public static JobReconciliationRecordsRequest getJobReconciliationRecordsRequest(
            MigrationJobRequestItem migrationJobRequestItem,String errorMessage) {
        ScheduledMigrationJobsVO scheduledMigrationJobsVO = getScheduledMigrationJobsVO();
        return JobReconciliationRecordsRequest.builder()
                .migrationJobId(scheduledMigrationJobsVO.getMigrationJobId())
                .migrationVersionId(scheduledMigrationJobsVO.getMigrationVersionId())
                .filePath(migrationJobRequestItem.getSourceFilePath())
                .fileName(migrationJobRequestItem.getFilename())
                .documentTitle(migrationJobRequestItem.getDocumentTitle())
                .otcsVersionId(stringToInteger(migrationJobRequestItem.getVersion()))
                .otcsObjectId(stringToInteger(migrationJobRequestItem.getOtcsParentId()))
                .attributeMetadata(migrationJobRequestItem.getAttributes().toString())
                .failureReason(errorMessage)
                .build();
    }

}
