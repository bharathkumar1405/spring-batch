package com.iqvia.cmp.importtool.connector;

import com.iqvia.cmp.importtool.partition.GenericPartitioner;
import com.iqvia.cmp.importtool.processor.OpenTextProcessing;
import com.iqvia.cmp.importtool.reader.GenericFileReader;
import com.iqvia.cmp.importtool.request.JobInput;
import com.iqvia.cmp.importtool.response.JobOutput;
import com.iqvia.cmp.importtool.writer.OracleDestinationWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.partition.support.Partitioner;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;

import java.io.Serializable;
import java.util.Map;


public interface Connector extends Serializable {

	Logger log = LoggerFactory.getLogger(Connector.class);
	
	void connect();

	/**
	 *
	 * @param connector
	 * @return
	 */
	default Partitioner getPartitionerStrategy(Connector connector) {
		log.debug("Connector -> getPartitionerStrategy {}", connector);
		return new GenericPartitioner(connector);
	}
	
	default ItemReader<JobInput> getReaderStrategy(Map<String, Object> contextMap, String name){
		log.debug("Connector -> getReaderStrategy::{}", name);
		return new GenericFileReader<>(contextMap);
	}
	
	default ItemProcessor<JobInput, JobOutput> getProcessorStrategy(Map<String, Object> contextMap, String name) {
		log.debug("Connector -> getProcessorStrategy :: {}", name);
		return new OpenTextProcessing<>(contextMap);
	}
	
	default ItemWriter<JobOutput> getWriterStrategy(Map<String, Object> contextMap, String name) {
		log.debug("Connector -> getWriterStrategy :: {}",name);
		return new OracleDestinationWriter<>(contextMap);
	}
	
	
}
