package com.iqvia.cmp.importtool.processor;

import com.iqvia.cmp.importtool.config.BatchConfigProperties;
import com.iqvia.cmp.importtool.service.OpenTextService;
import com.iqvia.cmp.importtool.util.MigrationJobUtil;
import com.iqvia.cmp.importtool.vo.MigrationJobRequestItem;
import com.iqvia.cmp.importtool.vo.ScheduledMigrationJobsVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.retry.support.RetrySynchronizationManager;

import java.util.Map;
import java.util.Objects;

public class OpenTextProcessing<I, O> implements ItemProcessor<I, O> {

    public static final Logger log = LoggerFactory.getLogger(OpenTextProcessing.class);

    private BatchConfigProperties configProperties;

	private OpenTextService openTextService;

    private ScheduledMigrationJobsVO request;

    public OpenTextProcessing(Map<String, Object> contextMap) {
    }

    @Autowired
	public void inject(OpenTextService openTextService,BatchConfigProperties configProperties){
		this.openTextService = openTextService;
		this.configProperties = configProperties;
        this.request = MigrationJobUtil.getJobRequestParameters();
	}

    @Override
    public O process(I item) {
        int retryCount = Objects.requireNonNull(RetrySynchronizationManager.getContext()).getRetryCount();
        String retryMessage = retryCount >0 ? "Retrying "+retryCount:"";
        log.info("{} OpenText Processing the record :: {} ", retryMessage ,item);
        MigrationJobRequestItem map = openTextService.processRecord((MigrationJobRequestItem) item,request);
        return (O)map;
    }


}
