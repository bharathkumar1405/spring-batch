package com.iqvia.cmp.importtool.controller;

import com.iqvia.cmp.importtool.dao.MigrationDAO;
import com.iqvia.cmp.importtool.request.MigrationJobRequest;
import com.iqvia.cmp.importtool.response.ScheduledMigrationJobsResponse;
import com.iqvia.cmp.importtool.vo.ScheduledMigrationJobsVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.*;
import org.springframework.batch.core.explore.JobExplorer;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

import static com.iqvia.cmp.importtool.config.ElvisImportBatchConfig.objectMapper;
import static com.iqvia.cmp.importtool.util.Constants.JOB_PARAMETERS;

@RestController
public class JobController {

	public static final Logger log = LoggerFactory.getLogger(JobController.class);


	private final MigrationDAO migrationDAO;


	private final JobLauncher myJobLauncher;

	private final JobExplorer jobExplorer;

	private final Job job;

	public JobController(MigrationDAO migrationDAO, JobLauncher myJobLauncher, JobExplorer jobExplorer, Job job) {
		this.migrationDAO = migrationDAO;
		this.myJobLauncher = myJobLauncher;
		this.jobExplorer = jobExplorer;
		this.job = job;
	}


	@PostMapping("/api/jobs/runManual")
	public String jobRunManual(@RequestBody ScheduledMigrationJobsVO scheduledMigrationJobsVO) {
		CompletableFuture<String> resultFuture = new CompletableFuture<>();
		log.info("job Run Manual for {}",LocalDateTime.now());
		try {
			scheduleJob(scheduledMigrationJobsVO, resultFuture);
			return resultFuture.get();
		} catch (InterruptedException | ExecutionException e) {
			log.error("Error Occurred in Job Controller",e);
			Thread.currentThread().interrupt();
		}
		return "ERROR";
	}

	private void scheduleJob(ScheduledMigrationJobsVO scheduledMigrationJobsVO, CompletableFuture<String> resultFuture) {
		try {
			log.info("Migration Job Id {} Started at {} ",scheduledMigrationJobsVO.getMigrationJobId(), LocalDateTime.now());
			JobParameters jobParameters = new JobParametersBuilder()
					.addString(JOB_PARAMETERS, objectMapper().writeValueAsString(scheduledMigrationJobsVO))
					.addLocalDateTime("dateTime",LocalDateTime.now())
					.toJobParameters();
			JobExecution jobExec = myJobLauncher.run(job, jobParameters);
			log.info("Migration Job Id {} with Batch job id :: {}",scheduledMigrationJobsVO.getMigrationJobId(), jobExec.getId());
			resultFuture.complete(jobExec.getId().toString());
		} catch (Exception e) {
			log.error("Error in job starting",e);
			resultFuture.complete("ERROR EXECUTING "+e.getMessage());
		}
	}


	@Scheduled(cron = "${batch.cron}")
	public void runJob(){
		log.info("Job started running at {}", LocalDateTime.now().atZone(ZoneId.systemDefault()));
		ScheduledMigrationJobsResponse jobs =  migrationDAO.fetchScheduledMigrationJobs(0);
		if(!CollectionUtils.isEmpty(jobs.getScheduledMigrationJobs())) {
			log.info("No Of jobs present {}", jobs.getScheduledMigrationJobs().size());
			jobs.getScheduledMigrationJobs().forEach(scheduledJob -> {

				CompletableFuture<String> resultFuture = new CompletableFuture<>();
				scheduleJob(scheduledJob, resultFuture);
				MigrationJobRequest req = MigrationJobRequest.builder()
						.migrationJobId(scheduledJob.getMigrationJobId())
						.jobStatus("Started").build();
				log.info("Job Started with {}", req);
			});
		}else {
			log.info("No Scheduled Jobs to run between {} and  {}",
					LocalDateTime.now().atZone(ZoneId.systemDefault()),
					LocalDateTime.now().atZone(ZoneId.systemDefault()).plusMinutes(30));
		}
	}

	@GetMapping("/api/job/status/{jobId}")
	public Map<String, Object> getJobStatus(@PathVariable("jobId") Long jobId) {
		JobExecution jobExecution = jobExplorer.getJobExecution(jobId);

		Map<String, Object> statusMap = new HashMap<>();

		if (jobExecution != null) {
			BatchStatus batchStatus = jobExecution.getStatus();
			statusMap.put("jobId", jobId);
			statusMap.put("status", batchStatus.toString());
			statusMap.put("startTime", jobExecution.getStartTime());
			statusMap.put("endTime", jobExecution.getEndTime());
		} else {
			statusMap.put("message", "Job ID: " + jobId + " not found.");
		}
		return statusMap;
	}

}
