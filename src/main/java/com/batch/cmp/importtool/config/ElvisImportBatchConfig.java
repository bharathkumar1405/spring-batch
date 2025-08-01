package com.iqvia.cmp.importtool.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.iqvia.cmp.importtool.connector.ConnectionFactory;
import com.iqvia.cmp.importtool.connector.Connector;
import com.iqvia.cmp.importtool.dao.MigrationDAO;
import com.iqvia.cmp.importtool.listener.JobStatusNotificationListener;
import com.iqvia.cmp.importtool.listener.StepStatusNotificationListener;
import com.iqvia.cmp.importtool.request.JobInput;
import com.iqvia.cmp.importtool.response.JobOutput;
import org.apache.commons.lang3.StringUtils;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.BatchConfigurationException;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.launch.support.TaskExecutorJobLauncher;
import org.springframework.batch.core.partition.PartitionHandler;
import org.springframework.batch.core.partition.support.Partitioner;
import org.springframework.batch.core.partition.support.TaskExecutorPartitionHandler;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.core.step.skip.AlwaysSkipItemSkipPolicy;
import org.springframework.batch.item.*;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.transaction.PlatformTransactionManager;

import java.util.Map;

import static com.iqvia.cmp.importtool.util.Constants.*;

@Configuration
@ConfigurationPropertiesScan
public class ElvisImportBatchConfig{
	
	private ConnectionFactory connectionFactory;
	private TaskExecutor workertaskExecutor;
	private BatchConfigProperties batchConfigProperties;
	private ApplicationContext context;
	
	public ElvisImportBatchConfig(ApplicationContext context,ConnectionFactory connectionFactory,TaskExecutor workertaskExecutor,
			BatchConfigProperties batchConfigProperties) {
		this.context = context;
		this.connectionFactory = connectionFactory;
		this.workertaskExecutor = workertaskExecutor;
		this.batchConfigProperties =batchConfigProperties;
	}

	@Bean
	JobLauncher myJobLauncher(JobRepository jobRepository, @Qualifier("taskExecutor") TaskExecutor taskExecutor) {
		try {
			TaskExecutorJobLauncher jobLauncher = new TaskExecutorJobLauncher();
			jobLauncher.setJobRepository(jobRepository);
			jobLauncher.setTaskExecutor(taskExecutor);
			jobLauncher.afterPropertiesSet();
			return jobLauncher;
		} catch (Exception e) {
			throw new BatchConfigurationException("Unable to configure the default job launcher", e);
		}
	}

	private JobExecutionListener jobListener(MigrationDAO migrationDAO) {
		return new JobStatusNotificationListener(migrationDAO,stepStatusNotificationListener());
	}

	@Bean
	StepStatusNotificationListener stepStatusNotificationListener(){
		return new StepStatusNotificationListener();
	}

	@Bean
	Job moveFilesJob(JobRepository jobRepository, PlatformTransactionManager transactionManager,Partitioner partitioner,
					 MigrationDAO migrationDAO) {
		return new JobBuilder(MOVE_FILES_JOB, jobRepository)
				.incrementer(new RunIdIncrementer())
				.listener(jobListener(migrationDAO))
				.start(partitionStep(jobRepository,transactionManager,partitioner))
				.build();
	}

	@Bean
	Step partitionStep(JobRepository jobRepository, PlatformTransactionManager transactionManager,
			Partitioner partitioner) 
	  throws UnexpectedInputException, ParseException {
	    return new StepBuilder(PARTITION_STEP, jobRepository)
	      .partitioner(WORKER_STEP, partitioner)
	      .partitionHandler(partitionHandler(jobRepository, transactionManager))
	      .build();
	}
	
	@Bean
    PartitionHandler partitionHandler(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        TaskExecutorPartitionHandler taskExecutorPartitionHandler = new TaskExecutorPartitionHandler();
        //taskExecutorPartitionHandler.setTaskExecutor(workertaskExecutor);
        taskExecutorPartitionHandler.setStep(moveFileStep(jobRepository, transactionManager));
        taskExecutorPartitionHandler.setGridSize(batchConfigProperties.partitionSize());

        return taskExecutorPartitionHandler;

    }
	
	@Bean
	@StepScope
	Partitioner partitioner() {
		Connector connector = connectionFactory.getInputSourceConnector();
		return connector.getPartitionerStrategy(connector);
	}
	


	@Bean
	Step moveFileStep(JobRepository jobRepository, PlatformTransactionManager transactionManager) {

		return new StepBuilder(MOVE_FILES_STEP, jobRepository)
				.<JobInput, JobOutput>chunk(batchConfigProperties.chunkSize(), transactionManager)
				.reader(fileReader(null, null,null))
				.processor(fileProcessor(null,null,null))
				.writer(fileWriter(null,null,null))
				.listener(stepStatusNotificationListener())
				.faultTolerant()
				.retry(Exception.class).retryLimit(batchConfigProperties.retryLimit())
				.faultTolerant()
				.skipPolicy(new AlwaysSkipItemSkipPolicy())
				.build();
	}
	
	@Bean
	@StepScope
	ItemReader<JobInput> fileReader(
			@Value("#{stepExecutionContext['connectionFactory']}") String connectorFac,
			@Value("#{stepExecutionContext['contextMap']}") Map<String,Object> contextMap,
			@Value("#{stepExecutionContext['THREAD_NAME']}") String name) {
		Connector connector = (Connector) context.getBean(StringUtils.uncapitalize(connectorFac));
		return connector.getReaderStrategy(contextMap,name);
	}

	@Bean
	@StepScope
	ItemProcessor<JobInput, JobOutput> fileProcessor(
			@Value("#{stepExecutionContext['connectionFactory']}") String connectorFac,
			@Value("#{stepExecutionContext['contextMap']}") Map<String,Object> contextMap,
			@Value("#{stepExecutionContext['THREAD_NAME']}") String name) {
		Connector connector = (Connector) context.getBean(StringUtils.uncapitalize(connectorFac));
		return connector.getProcessorStrategy(contextMap,name);

	}

	@Bean
	@StepScope
	ItemWriter<JobOutput> fileWriter(
			@Value("#{stepExecutionContext['connectionFactory']}") String connectorFac,
			@Value("#{stepExecutionContext['contextMap']}") Map<String,Object> contextMap,
			@Value("#{stepExecutionContext['THREAD_NAME']}") String name) {
		Connector connector = (Connector) context.getBean(StringUtils.uncapitalize(connectorFac));
		return connector.getWriterStrategy(contextMap,name);
	}


	@Bean
	public static ObjectMapper objectMapper() {
		ObjectMapper mapper = new ObjectMapper();
		mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES,false);
		mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
		return new ObjectMapper();
	}
}
