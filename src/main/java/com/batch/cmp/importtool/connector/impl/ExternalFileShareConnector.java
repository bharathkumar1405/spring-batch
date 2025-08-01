package com.iqvia.cmp.importtool.connector.impl;

import com.iqvia.cmp.importtool.config.BatchConfigProperties;
import com.iqvia.cmp.importtool.connector.Connector;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class ExternalFileShareConnector implements Connector {
	
	private static final long serialVersionUID = 1L;
	
	private transient Logger log = LoggerFactory.getLogger(ExternalFileShareConnector.class);

	private BatchConfigProperties configProperties;
	
	public ExternalFileShareConnector(BatchConfigProperties configProperties) {
		this.configProperties =  configProperties;
	}

	@Override
	public void connect() {
		log.info("ExternalFileShareConnector Connecting");
	}
	
	/*@Override
	public ItemProcessor<JobInput, JobOutput> getProcessorStrategy(Map<String, Object> contextMap, String name) {
		log.info("Connecting to Processor :: {}", name);
		return new ExternalFileShareProcessing<>(contextMap);
	}*/


}
