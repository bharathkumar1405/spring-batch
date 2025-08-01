package com.iqvia.cmp.importtool.listener;

import com.iqvia.cmp.importtool.dao.MigrationDAO;
import com.iqvia.cmp.importtool.request.JobHistoryReportRequest;
import com.iqvia.cmp.importtool.util.Constants;
import com.iqvia.cmp.importtool.vo.ScheduledMigrationJobsVO;
import lombok.NonNull;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.batch.core.StepExecution;

import java.time.Duration;

import static com.iqvia.cmp.importtool.util.Constants.JOB_PARAMETERS;
import static com.iqvia.cmp.importtool.util.Constants.PARTITION_STEP;
import static com.iqvia.cmp.importtool.util.DateTimeUtil.*;
import static com.iqvia.cmp.importtool.util.ObjectMapperUtil.parseJson;


public class JobStatusNotificationListener implements JobExecutionListener {

	public static final Logger log= LoggerFactory.getLogger(JobStatusNotificationListener.class);

	private final MigrationDAO migrationDAO;

	private final StepStatusNotificationListener stepStatusNotificationListener;


	public JobStatusNotificationListener(MigrationDAO migrationDAO,StepStatusNotificationListener stepStatusNotificationListener) {
		this.migrationDAO = migrationDAO;
        this.stepStatusNotificationListener = stepStatusNotificationListener;
    }

	@Override
	public void beforeJob(@NonNull JobExecution jobExecution) {
		int migrationJobId = getMigrationId(jobExecution);
		log.info("Job Started  {}::{} :: {}::",jobExecution.getJobInstance().getJobName(), jobExecution.getId(),jobExecution.getJobParameters());
		stepStatusNotificationListener.setDuplicateExceptionCount(0);
		migrationDAO.updateMigrationJobStatus(migrationJobId, Constants.JOB_STATUS.IN_PROGRESS.label);
	}

	private static int getMigrationId(JobExecution jobExecution) {
		String jobParams = jobExecution.getJobParameters().getString(JOB_PARAMETERS);
		ScheduledMigrationJobsVO scheduledMigrationJobsVO = parseJson(jobParams, ScheduledMigrationJobsVO.class);
		return scheduledMigrationJobsVO.getMigrationJobId();
	}

	@Override
	public void afterJob(@NonNull JobExecution jobExecution) {
		int migrationJobId = getMigrationId(jobExecution);
		if(jobExecution.getStatus()==BatchStatus.COMPLETED) {
			log.info("Job completed successfully");
			log.info("Job Migration Id {} afterJob name {}::{} ::",migrationJobId, jobExecution.getJobInstance().getJobName(), jobExecution.getJobId());
			logStepsAndUpdateDB(migrationJobId,jobExecution,Constants.JOB_STATUS.SUCCESS.label);
		}else {
			log.info("Job failed {}::{}:: {}",migrationJobId,jobExecution.getJobInstance().getJobName(), jobExecution.getStatus());
			log.info("Spring Batch Job Id  {}::{} :: ",jobExecution.getJobInstance().getJobName(), jobExecution.getJobId());
			logStepsAndUpdateDB(migrationJobId,jobExecution,Constants.JOB_STATUS.FAILED.label);
		}
	}


	private void logStepsAndUpdateDB(int migrationJobId, JobExecution jobExecution, String jobStatus) {
		long totalRead =0;
		long totalWrite =0;
		long totalSkipped =0;
		long totalReadSkip =0;
		long totalProcessSkip =0;
		long totalWriteSkip = 0;
		for(StepExecution stepExecution: jobExecution.getStepExecutions()){
			if(StringUtils.containsIgnoreCase(stepExecution.getStepName(),PARTITION_STEP)) {
				totalRead = stepExecution.getReadCount();
				totalWrite = stepExecution.getWriteCount();
				totalSkipped = stepExecution.getSkipCount();
				totalReadSkip = stepExecution.getReadSkipCount();
				totalProcessSkip = stepExecution.getProcessSkipCount();
				totalWriteSkip = stepExecution.getWriteSkipCount();
			}
			long readCount = stepExecution.getReadCount();
			long writeCount = stepExecution.getWriteCount();
			long skipCount = stepExecution.getSkipCount();
			log.debug("Step read count: {} :: {}", stepExecution.getStepName(),readCount);
			log.debug("Step write count:{} :: {}", stepExecution.getStepName(),writeCount);
			log.debug("Step skip count: {} ::{}", stepExecution.getStepName(),skipCount);

			log.debug("Step read skip count: {} :: {}", stepExecution.getStepName(),readCount);
			log.debug("Step process skip count:{} :: {}", stepExecution.getStepName(),writeCount);
			log.debug("Step write skip count: {} ::{}", stepExecution.getStepName(),skipCount);
			if(!stepExecution.getFailureExceptions().isEmpty()) {
				log.info("failed {} error {}", stepExecution.getStepName(), stepExecution.getFailureExceptions());
			}
		}

		long totalDuplicates =stepStatusNotificationListener.getDuplicateExceptionCount();
		log.info("================JOB STATUS ========================");
		log.info("Failures {}", jobExecution.getAllFailureExceptions());
		log.info("Total Job read count: {}", totalRead);
		log.info("Total Job write count: {}", totalWrite);
		log.info("Total Job skip count: {}", totalSkipped-totalDuplicates);
		log.info("Total Job Duplicate count {}",stepStatusNotificationListener.getDuplicateExceptionCount());
		log.info("==================END======================");

		log.info("==============ERROR LISTENERS ==========================");
		log.info("Total Job read Error count: {}", totalReadSkip);
		log.info("Total Job process Error count: {} duplicates; {}", totalProcessSkip,totalDuplicates);
		log.info("Total Job write Error count: {}", totalWriteSkip);
		log.info("========================================");

		Duration jobExecutionDuration = calculateDuration(jobExecution.getStartTime(),
				jobExecution.getEndTime());
		String duration = formatDuration(jobExecutionDuration);
		log.info("Total Duration time {}", duration);

		JobHistoryReportRequest historyReportRequest = JobHistoryReportRequest.builder()
				.migrationJobId(migrationJobId)
				.jobStatus(jobStatus)
				.jobStartTime(convertLocalDateTimeToDBPattern(jobExecution.getStartTime()))
				.jobEndTime(convertLocalDateTimeToDBPattern(jobExecution.getStartTime()))
				.jobDuration(duration)
				.totalCount((int)totalRead)
				.successCount((int)totalWrite)
				.failCount((int)totalSkipped)
				.duplicateCount((int)totalDuplicates)
				.build();

		migrationDAO.updateMigrationJobStatus(migrationJobId, Constants.JOB_STATUS.SUCCESS.label);
		migrationDAO.createJobHistoryRecord(historyReportRequest);
	}

}
