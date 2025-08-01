package com.iqvia.cmp.importtool.util;

import java.util.Map;

import static com.iqvia.cmp.importtool.config.CSVHeaderMappingConfig.getCsvHeaderMapping;

public class Constants {

	private Constants() {}
	public enum JOB_STATUS {SCHEDULED("Scheduled"), IN_PROGRESS("InProgress"),SUCCESS("Success"),FAILED("Failed");
		public final String label;
		JOB_STATUS(String label) {
			this.label = label;
		}
	}
	public static final String FILE_SHARE = "FILE_SHARE";
	public static final String SHARE_POINT = "SHARE_POINT";
	public static final String CONTEXT_MAP = "contextMap";
	public static final String CONNECTOR = "connectionFactory";
	public static final String SOURCE_PATH = "sourcePath";
	public static final String DESTINATION_PATH = "destinationPath";
	public static final String THREAD = "THREAD ";
	public static final String THREAD_NAME = "THREAD_NAME";
	public static final String PARTITION = "partition ";
	public static final String SOURCE_PATH_LIST ="SOURCE_PATH_LIST";


	public static final String JOB_PARAMETERS = "jobParameters";
	
	public static final String MOVE_FILES_JOB = "moveFilesJob";
	public static final String PARTITION_STEP = "partitionStep";
	public static final String WORKER_STEP = "workerStep";
	public static final String MOVE_FILES_STEP = "moveFileStep";

	//properties
	public static final String BATCH_CONFIG = "batch.config";
	public static final String CSV_HEADER_CONFIG = "csv.fixed-headers";

	//openText API Constants
	public static final String API_AUTH = "/api/v1/auth";


	//openText Constants
	public static final String USER_NAME = "username";
	public static final String PASSWORD = "password";
	public static final String TICKET = "ticket";
	public static final String DATE ="Date";
	public static final String OTCS_TICKET_EXPIRES ="OTCSTicketExpires";


	public static final String WHERE_TYPE = "where_type";
	public static final String WHERE_NAME = "where_name";
	public static final String OTCS_FILE_TYPE_144 = "144";
	public static final String OTCS_FILE_TYPE_0 = "0";

	
	public static final String START_TIME_LOGGER ="{} - Start = {}";
	public static final String END_TIME_LOGGER ="{} - End = {}";
	public static final String RESULTS_LOGGER ="Results: {}";
	public static final String RESULTS_SIZE ="Results Size: {}";
	public static final String DATA_NOT_FOUND_LOGGER ="Data Not Found";

	//date patterns
	public static final String UI_DATE_PATTERN = "dd-MM-yyyy'T'HH:mm:ss";
	public static final String DB_DATE_PATTERN = "MM/dd/yyyy hh:mm:ss a";
	public static final String MM_DD_YYYY_HH_MM_SS = "MM/dd/yyyy HH:mm:ss";

	public static final String DESTINATION_CONNECTOR_SK = "destination_connector";

	//CSV POJO Variables
	public static final String SOURCE_FILE_PATH_POJO = "sourceFilePath";
	public static final String DOCUMENT_TITLE_POJO = "documentTitle";
	public static final String FILENAME_POJO = "filename";
	public static final String VERSION_POJO = "version";

	public static final Map<String,String> CSV_HEADERS_MAPPING = getCsvHeaderMapping();


	public static final String HEADERS_HEADER_NAME = "headers.header-name.";



}

