package com.iqvia.cmp.importtool.reader;

import com.iqvia.cmp.importtool.config.BatchConfigProperties;
import com.iqvia.cmp.importtool.util.MigrationJobUtil;
import com.iqvia.cmp.importtool.vo.MigrationJobRequestItem;
import com.iqvia.cmp.importtool.vo.ScheduledMigrationJobsVO;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.item.ItemReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.Iterator;
import java.util.List;
import java.util.Map;

import static com.iqvia.cmp.importtool.util.Constants.SOURCE_PATH_LIST;

@Component
@StepScope
public class GenericFileReader<I> implements ItemReader<I> {
   
    Logger log= LoggerFactory.getLogger(getClass());
 
    private Iterator<I> fileIterator;
	private BatchConfigProperties configProperties;


	public GenericFileReader(Map<String, Object> contextMap) {
    	List<Object> list = (List<Object>)contextMap.get(SOURCE_PATH_LIST);
		ScheduledMigrationJobsVO jobRequest = MigrationJobUtil.getJobRequestParameters();
		 if(!CollectionUtils.isEmpty(list)){
    		log.info("GenericFileReader reading From list size :: {}", list.size());
    		this.fileIterator = (Iterator<I>) list.iterator();
    	}
	}

	@Autowired
	public void injectBeans(BatchConfigProperties configProperties) {
		this.configProperties =configProperties;
	}

	@Override
    public I read() throws Exception {
        if (fileIterator != null && fileIterator.hasNext()) {
        	I path = fileIterator.next();
        	log.info("GenericFileReader -> read {}",path);
			if(StringUtils.containsAnyIgnoreCase(((MigrationJobRequestItem) path).getFilename(),
					configProperties.ignoredFilenames().toArray(String[]::new))){
				log.info("GenericFileReader -> SKipping the  {}",path);
				throw new Exception("Illegal File "+path);
			}
            return path;
        }
        return null;
    }

}
