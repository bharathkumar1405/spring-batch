package com.iqvia.cmp.importtool.listener;

import com.iqvia.cmp.importtool.dao.MigrationDAO;
import com.iqvia.cmp.importtool.exception.DuplicateNodeException;
import com.iqvia.cmp.importtool.request.JobReconciliationRecordsRequest;
import com.iqvia.cmp.importtool.vo.MigrationJobRequestItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.annotation.AfterChunk;
import org.springframework.batch.core.annotation.OnSkipInProcess;
import org.springframework.batch.core.annotation.OnSkipInRead;
import org.springframework.batch.core.annotation.OnSkipInWrite;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static com.iqvia.cmp.importtool.util.MigrationJobUtil.getJobReconciliationRecordsRequest;

public class StepStatusNotificationListener {

	Logger log = LoggerFactory.getLogger(StepStatusNotificationListener.class);

	private AtomicInteger duplicateExceptionCount = new AtomicInteger(0);

	List<JobReconciliationRecordsRequest> errorsList = new ArrayList<>();

	private MigrationDAO migrationDAO;

	@Autowired
	public void setMigrationDAO(MigrationDAO migrationDAO) {
		this.migrationDAO = migrationDAO;
	}

	/**@OnReadError
	public void onReadError(Exception e) {
		log.info("On Read Error {}",e.getCause());
	}
	
	//@AfterRead
	public void afterread() {
		log.info("afterread");
	}
	
	//@AfterChunk
	public void afterchunk() {
		log.info("afterchunk");
	}
	
	//@OnProcessError
	public <T> void onProcessError(T s, Exception e) {
		log.info("On Process Error {} {}",s,e.getCause());
	}
	
	//@AfterProcess
	public void afterProcess(String s, Map result) {
		log.info("afterProcess {} ",s);
	}
	
	
	//@BeforeWrite
	public void beforeWrite() {
		log.info("beforeWrite");
	}

	@OnWriteError
	public void onWriteError() {
		log.info("On Write Error");
	}
	
	//@AfterWrite
	public void afterwrite() {
		log.info("afterwrite");
	} **/

	@OnSkipInRead
	public void onSkipInRead(Throwable t) {
		log.info("onSkipInRead {}",t.getMessage());
	}

	@OnSkipInProcess
	public <T> void onSkipInProcess(T item, Throwable t) {

		log.info("OnSkipInProcess Error {}  \n object {}",t.getMessage(),item);
		if (t instanceof DuplicateNodeException) {
			duplicateExceptionCount.incrementAndGet();
		}
		if(item instanceof  MigrationJobRequestItem migrationJobRequestItem) {
			JobReconciliationRecordsRequest error = getJobReconciliationRecordsRequest(migrationJobRequestItem,
					t.getMessage());
			errorsList.add(error);
		}

	}


	@OnSkipInWrite
	public <T> void onSkipInWrite(T item, Throwable t) {
		log.info("onSkipInWrite {}",item);
		if(item instanceof  MigrationJobRequestItem migrationJobRequestItem) {
			JobReconciliationRecordsRequest error = getJobReconciliationRecordsRequest(migrationJobRequestItem,
					t.getMessage());
			errorsList.add(error);
		}
	}

	//@AfterStep
	/**public void afterStep(StepExecution stepExecution) {
		long readCount = stepExecution.getReadCount();
		long writeCount = stepExecution.getWriteCount();
		long skipCount = stepExecution.getSkipCount();
		log.info("Step read count: {} :: {}", stepExecution.getStepName(),readCount);
		log.info("Step write count: {} :: {}", stepExecution.getStepName(),writeCount);
		log.info("Step skip count: {} :: {}", stepExecution.getStepName(),skipCount);
		log.info("afterStep {}",map);
	}*/

	@AfterChunk
	public void afterChunk() {
		if(!errorsList.isEmpty()){
			log.info("failed size in chunk {}",errorsList.size());
			migrationDAO.writeReconciliationReport(errorsList);
		}
		errorsList.clear();
	}


	public int getDuplicateExceptionCount() {
		return duplicateExceptionCount.get();
	}

	public void setDuplicateExceptionCount(int duplicateExceptionCount) {
		this.duplicateExceptionCount = new AtomicInteger(duplicateExceptionCount);
	}

}
