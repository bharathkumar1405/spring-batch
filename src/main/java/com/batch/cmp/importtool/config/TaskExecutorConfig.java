package com.iqvia.cmp.importtool.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
public class TaskExecutorConfig {

	@Value("${pool.size.job}")
	private int jobPoolSize;
	@Value("${pool.size.job.queue}")
	private int jobQueuePoolSize;
	
	@Value("${pool.size.worker}")
	private int workerPoolSize;
	
	@Bean
	TaskExecutor taskExecutor() {
		ThreadPoolTaskExecutor taskExecutor = new ThreadPoolTaskExecutor();
		taskExecutor.setCorePoolSize(jobPoolSize);
		taskExecutor.setMaxPoolSize(jobPoolSize);
		taskExecutor.setQueueCapacity(jobQueuePoolSize);
		taskExecutor.setThreadNamePrefix("job-schedule-pool-");
		taskExecutor.setWaitForTasksToCompleteOnShutdown(true);
		taskExecutor.initialize();
		return taskExecutor;
	}
	
	
	@Bean
	TaskExecutor workertaskExecutor() {
		ThreadPoolTaskExecutor taskExecutor = new ThreadPoolTaskExecutor();
		taskExecutor.setCorePoolSize(workerPoolSize);
		taskExecutor.setMaxPoolSize(workerPoolSize);
		taskExecutor.setThreadNamePrefix("worker-exec-");
		taskExecutor.setWaitForTasksToCompleteOnShutdown(true);
		taskExecutor.initialize();
		return taskExecutor;
	}	 

}
