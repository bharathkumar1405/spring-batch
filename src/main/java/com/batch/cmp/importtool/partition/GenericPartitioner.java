package com.iqvia.cmp.importtool.partition;

import com.iqvia.cmp.importtool.connector.Connector;
import com.iqvia.cmp.importtool.util.CsvFileReadUtil;
import com.iqvia.cmp.importtool.util.MigrationJobUtil;
import com.iqvia.cmp.importtool.vo.MigrationJobRequestItem;
import com.iqvia.cmp.importtool.vo.ScheduledMigrationJobsVO;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.partition.support.Partitioner;
import org.springframework.batch.item.ExecutionContext;
import org.springframework.beans.factory.annotation.Value;

import java.util.List;
import java.util.Map;

import static com.iqvia.cmp.importtool.partition.SubFolderPartitionUtil.subFolderPartition;
import static com.iqvia.cmp.importtool.partition.CSVFilePartitionUtil.filePartition;
import static org.apache.commons.lang3.BooleanUtils.TRUE;

public class GenericPartitioner implements Partitioner {

	Logger log = LoggerFactory.getLogger(getClass());
	
	@Value("${partition.file.type}")
	String fileType;

	private final ScheduledMigrationJobsVO jobParameters;

	private final Connector connector;

	public GenericPartitioner(Connector connector) {
		this.connector = connector;
		jobParameters = MigrationJobUtil.getJobRequestParameters();
	}

	@Override
	public Map<String, ExecutionContext> partition(int gridSize) {
		log.info("GRID size {}", gridSize);
		Map<String, ExecutionContext> result = null;
		boolean isCsv = StringUtils.equalsIgnoreCase(jobParameters.getCsvFileMigration(),TRUE);
		String csvFileLocation = jobParameters.getCsvLocationPath();
		if(isCsv &&
				StringUtils.containsIgnoreCase(csvFileLocation, fileType)){
			log.info("Only Paths in CSV file {} are processed ", jobParameters.getCsvLocationPath());
			result = filePartition(connector.getClass().getSimpleName(),jobParameters,gridSize);
		}else if (StringUtils.containsIgnoreCase(csvFileLocation, fileType)) {
			log.info("Source Path is root folder reading subfolder partition and getting the attributes from CSV {}"
					,jobParameters.getCsvLocationPath());
			List<MigrationJobRequestItem> csvList = CsvFileReadUtil.csvFileReader(jobParameters);
			result = subFolderPartition(connector.getClass().getSimpleName(),jobParameters);
		} else {
			log.info("Source Path is root folder reading subfolder partition ");
			result = subFolderPartition(connector.getClass().getSimpleName(),jobParameters);
		}
		return result;
	}


}
