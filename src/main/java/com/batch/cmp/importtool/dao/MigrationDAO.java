package com.iqvia.cmp.importtool.dao;

import com.iqvia.cmp.importtool.dao.sp.GenericSP;
import com.iqvia.cmp.importtool.helper.DAOHelper;
import com.iqvia.cmp.importtool.mapper.GenericParameterizedBeanPropertyRowMapper;
import com.iqvia.cmp.importtool.request.DestinationConnectorRequest;
import com.iqvia.cmp.importtool.request.JobHistoryReportRequest;
import com.iqvia.cmp.importtool.request.JobReconciliationRecordsRequest;
import com.iqvia.cmp.importtool.request.MigrationJobRequest;
import com.iqvia.cmp.importtool.request.MigrationJobStatusRequest;
import com.iqvia.cmp.importtool.request.SourceConnectorRequest;
import com.iqvia.cmp.importtool.response.*;
import com.iqvia.cmp.importtool.util.Constants;
import com.iqvia.cmp.importtool.util.DBConstants;
import com.iqvia.cmp.importtool.vo.*;

import org.apache.commons.lang3.StringUtils;
import org.hibernate.dialect.OracleTypes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.Types;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Map;

import static com.iqvia.cmp.importtool.service.PasswordEncryptionService.encrypt;
import static com.iqvia.cmp.importtool.util.Constants.MM_DD_YYYY_HH_MM_SS;
import static com.iqvia.cmp.importtool.util.DateTimeUtil.convertStringToSQLDate;

@Service
public class MigrationDAO {

	@Autowired
	@Qualifier("elvisJdbcTemplate")
	private JdbcTemplate elvisJdbcTemplate;
	
	private GenericSP genericSP;
	
	@Autowired
	private DAOHelper daoHelper;
	
	private static Logger log = LoggerFactory.getLogger(MigrationDAO.class);
	
	@SuppressWarnings("unchecked")
	public SourceConnectorTypesResponse fetchSourceConnectorTypes() {
		
		log.info("Start fetchSourceConnectorTypes method in DealDAO");
		
		Map<String, Object> results = null; // map
		List<GenericSPVO> lstGenericInputSPVO = null; // List Input
		List<GenericSPVO> lstGenericOutputSPVO = null; // List Output
		SourceConnectorTypesResponse sourceConnectorTypesRes = null;
 
		try {
 
			lstGenericInputSPVO = new ArrayList<>();
			
			// Creation of Output to SP
			lstGenericOutputSPVO = daoHelper.getSpCommonOutParams();
			lstGenericOutputSPVO.add(
					daoHelper.setSpOutputParameter(DBConstants.OUT_RETURN_SOURCE_CONNECTOR_TYPES, OracleTypes.CURSOR,
							GenericParameterizedBeanPropertyRowMapper.newInstance(SourceConnectorTypesVO.class)));
 
			genericSP = new GenericSP(elvisJdbcTemplate, DBConstants.PROC_FETCH_SOURCE_CONNECTOR_TYPES, lstGenericInputSPVO,
					lstGenericOutputSPVO);
 
			log.info(Constants.START_TIME_LOGGER, DBConstants.PROC_FETCH_SOURCE_CONNECTOR_TYPES, Calendar.getInstance().getTime());
			results = genericSP.execute(lstGenericInputSPVO);
			log.info(Constants.RESULTS_SIZE, results.size());
			log.info(Constants.RESULTS_LOGGER, results);
			log.info(Constants.END_TIME_LOGGER,DBConstants.PROC_FETCH_SOURCE_CONNECTOR_TYPES, Calendar.getInstance().getTime());
			sourceConnectorTypesRes = daoHelper.convertMapToFetchSourceConnTypesResObj(results);
 
		} catch (Exception e) {
			log.error("Error occurred while fetching the Source Connector Types : ", e);
		}
		log.info("End fetchSourceConnectorTypes method in DealDAO");
		return sourceConnectorTypesRes;
	}
	
	@SuppressWarnings("unchecked")
	public BaseResponse updateSourceConnector(SourceConnectorRequest sourceConnRequest) {
		
		log.info("Start updateSourceConnector method in DealDAO");
		
		Map<String, Object> results = null; // map
		List<GenericSPVO> lstGenericInputSPVO = null; // List Input
		List<GenericSPVO> lstGenericOutputSPVO = null; // List Output
		BaseResponse updateSourceConnResp = null;
 
		try {
 
			lstGenericInputSPVO = new ArrayList<>();
			
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_SOURCE_CONNECTOR_ID, Types.INTEGER, 
					sourceConnRequest.getSourceConnectorId()));
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_SOURCE_CONNECTOR_NAME, Types.VARCHAR, 
					sourceConnRequest.getSourceConnectorName()));
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_SOURCE_CONNECTOR_TYPE_ID, Types.INTEGER, 
					sourceConnRequest.getSourceConnectorTypeId()));
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_SOURCE_BASE_PATH_URL, Types.VARCHAR, 
					sourceConnRequest.getSourceBasePathUrl()));
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_SOURCE_SVC_ACCT_NAME, Types.VARCHAR, 
					sourceConnRequest.getSourceUserName()));
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_SOURCE_SVC_ACCT_PWD, Types.VARCHAR,
					encrypt(sourceConnRequest.getSourcePassword())));
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_MODIFIED_BY, Types.VARCHAR, 
					sourceConnRequest.getModifiedBy()));
			
			// Creation of Output to SP
			lstGenericOutputSPVO = daoHelper.getSpCommonOutParams();
 
			genericSP = new GenericSP(elvisJdbcTemplate, DBConstants.PROC_UPDATE_SOURCE_CONNECTOR, lstGenericInputSPVO,
					lstGenericOutputSPVO);
 
			log.info(Constants.START_TIME_LOGGER, DBConstants.PROC_UPDATE_SOURCE_CONNECTOR, Calendar.getInstance().getTime());
			results = genericSP.execute(lstGenericInputSPVO);
			log.info(Constants.RESULTS_SIZE, results.size());
			log.info(Constants.RESULTS_LOGGER, results);
			log.info(Constants.END_TIME_LOGGER,DBConstants.PROC_UPDATE_SOURCE_CONNECTOR, Calendar.getInstance().getTime());
			if(results != null) {
				updateSourceConnResp = new BaseResponse();
				updateSourceConnResp = daoHelper.setOutReturnParams(results, updateSourceConnResp);
			}
 
		} catch (Exception e) {
			log.error("Error occurred while updating the Source Connector : ", e);
		}
		log.info("End updateSourceConnector method in DealDAO");
		return updateSourceConnResp;
	}
	
	@SuppressWarnings("unchecked")
	public BaseResponse deleteSourceConnector(Integer sourceConnectorId) {
		
		log.info("Start deleteSourceConnector method in DealDAO");
		
		Map<String, Object> results = null; // map
		List<GenericSPVO> lstGenericInputSPVO = null; // List Input
		List<GenericSPVO> lstGenericOutputSPVO = null; // List Output
		BaseResponse deleteSourceConnResp = null;
 
		try {
 
			lstGenericInputSPVO = new ArrayList<>();
			
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_SOURCE_CONNECTOR_ID, 
					Types.INTEGER, sourceConnectorId));
			
			// Creation of Output to SP
			lstGenericOutputSPVO = daoHelper.getSpCommonOutParams();
 
			genericSP = new GenericSP(elvisJdbcTemplate, DBConstants.PROC_DELETE_SOURCE_CONNECTOR, lstGenericInputSPVO,
					lstGenericOutputSPVO);
 
			log.info(Constants.START_TIME_LOGGER, DBConstants.PROC_DELETE_SOURCE_CONNECTOR, Calendar.getInstance().getTime());
			results = genericSP.execute(lstGenericInputSPVO);
			log.info(Constants.RESULTS_SIZE, results.size());
			log.info(Constants.RESULTS_LOGGER, results);
			log.info(Constants.END_TIME_LOGGER,DBConstants.PROC_DELETE_SOURCE_CONNECTOR, Calendar.getInstance().getTime());
			if(results != null) {
				deleteSourceConnResp = new BaseResponse();
				deleteSourceConnResp = daoHelper.setOutReturnParams(results, deleteSourceConnResp);
			}
 
		} catch (Exception e) {
			log.error("Error occurred while deleting the Source Connector : ", e);
		}
		log.info("End deleteSourceConnector method in DealDAO");
		return deleteSourceConnResp;
	}
	
	@SuppressWarnings("unchecked")
	public SourceConnectorResponse fetchSourceConnectors(Integer pageNumber, Integer recordsPerPage) {
		
		log.info("Start fetchSourceConnectors method in DealDAO");
		
		Map<String, Object> results = null; // map
		List<GenericSPVO> lstGenericInputSPVO = null; // List Input
		List<GenericSPVO> lstGenericOutputSPVO = null; // List Output
		SourceConnectorResponse sourceConnectorRes = null;
 
		try {
 
			lstGenericInputSPVO = new ArrayList<>();
			Map<String, Object> resultSetIndexMap = daoHelper.getResultSetIndex(pageNumber, recordsPerPage);
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_FROM_INDEX, 
					Types.INTEGER, resultSetIndexMap.get(DBConstants.FROM_INDEX)));
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_TO_INDEX, 
					Types.INTEGER, resultSetIndexMap.get(DBConstants.TO_INDEX)));
			
			// Creation of Output to SP
			lstGenericOutputSPVO = daoHelper.getSpCommonOutParams();
			lstGenericOutputSPVO.add(
					daoHelper.setSpOutputParameter(DBConstants.OUT_RETURN_TOTAL_RECORDS, Types.INTEGER));
			lstGenericOutputSPVO.add(
					daoHelper.setSpOutputParameter(DBConstants.OUT_RETURN_SOURCE_CONNECTORS_LIST, OracleTypes.CURSOR,
							GenericParameterizedBeanPropertyRowMapper.newInstance(SourceConnectorVO.class)));
 
			genericSP = new GenericSP(elvisJdbcTemplate, DBConstants.PROC_FETCH_SOURCE_CONNECTORS, lstGenericInputSPVO,
					lstGenericOutputSPVO);
 
			log.info(Constants.START_TIME_LOGGER, DBConstants.PROC_FETCH_SOURCE_CONNECTORS, Calendar.getInstance().getTime());
			results = genericSP.execute(lstGenericInputSPVO);
			log.info(Constants.RESULTS_SIZE, results.size());
			log.info(Constants.RESULTS_LOGGER, results);
			log.info(Constants.END_TIME_LOGGER,DBConstants.PROC_FETCH_SOURCE_CONNECTORS, Calendar.getInstance().getTime());
			sourceConnectorRes = daoHelper.convertMapToFetchSourceConnResObj(results);
 
		} catch (Exception e) {
			log.error("Error occurred while fetching the Source Connectors : ", e);
		}
		log.info("End fetchSourceConnectors method in DealDAO");
		return sourceConnectorRes;
	}
	
	@SuppressWarnings("unchecked")
	public DestinationConnectorTypesResponse fetchDestinationConnectorTypes() {
		
		log.info("Start fetchDestinationConnectorTypes method in DealDAO");
		
		Map<String, Object> results = null; // map
		List<GenericSPVO> lstGenericInputSPVO = null; // List Input
		List<GenericSPVO> lstGenericOutputSPVO = null; // List Output
		DestinationConnectorTypesResponse destConnTypesRes = null;
 
		try {
 
			lstGenericInputSPVO = new ArrayList<>();
			
			// Creation of Output to SP
			lstGenericOutputSPVO = daoHelper.getSpCommonOutParams();
			lstGenericOutputSPVO.add(
					daoHelper.setSpOutputParameter(DBConstants.OUT_RETURN_DESTINATION_CONNECTOR_TYPES, OracleTypes.CURSOR,
							GenericParameterizedBeanPropertyRowMapper.newInstance(DestinationConnectorTypesVO.class)));
 
			genericSP = new GenericSP(elvisJdbcTemplate, DBConstants.PROC_FETCH_DESTINATION_CONNECTOR_TYPES, lstGenericInputSPVO,
					lstGenericOutputSPVO);
 
			log.info(Constants.START_TIME_LOGGER, DBConstants.PROC_FETCH_DESTINATION_CONNECTOR_TYPES, Calendar.getInstance().getTime());
			results = genericSP.execute(lstGenericInputSPVO);
			log.info(Constants.RESULTS_SIZE, results.size());
			log.info(Constants.RESULTS_LOGGER, results);
			log.info(Constants.END_TIME_LOGGER,DBConstants.PROC_FETCH_DESTINATION_CONNECTOR_TYPES, Calendar.getInstance().getTime());
			destConnTypesRes = daoHelper.convertMapToFetchDestConnTypesResObj(results);
 
		} catch (Exception e) {
			log.error("Error occurred while fetching the Destination Connector Types : ", e);
		}
		log.info("End fetchDestinationConnectorTypes method in DealDAO");
		return destConnTypesRes;
	}
	
	@SuppressWarnings("unchecked")
	public BaseResponse updateDestinationConnector(DestinationConnectorRequest destinationConnRequest) {
		
		log.info("Start updateDestinationConnector method in DealDAO");
		
		Map<String, Object> results = null; // map
		List<GenericSPVO> lstGenericInputSPVO = null; // List Input
		List<GenericSPVO> lstGenericOutputSPVO = null; // List Output
		BaseResponse destinationConnectorRes = null;
 
		try {
 
			lstGenericInputSPVO = new ArrayList<>();
			
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_DEST_CONNECTOR_ID, Types.INTEGER, 
					destinationConnRequest.getDestConnectorId()));
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_DEST_CONNECTOR_NAME, Types.VARCHAR, 
					destinationConnRequest.getDestConnectorName()));
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_DEST_CONNECTOR_TYPE_ID, Types.INTEGER, 
					destinationConnRequest.getDestConnectorTypeId()));
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_BASE_PATH_URL, Types.VARCHAR, 
					destinationConnRequest.getDestBasePathUrl()));
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_SVC_ACCT_NAME, Types.VARCHAR, 
					destinationConnRequest.getDestUserName()));
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_SVC_ACCT_PWD, Types.VARCHAR, 
					encrypt(destinationConnRequest.getDestPassword())));
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_MODIFIED_BY, Types.VARCHAR, 
					destinationConnRequest.getModifiedBy()));
			
			// Creation of Output to SP
			lstGenericOutputSPVO = daoHelper.getSpCommonOutParams();
 
			genericSP = new GenericSP(elvisJdbcTemplate, DBConstants.PROC_UPDATE_DESTINATION_CONNECTOR, lstGenericInputSPVO,
					lstGenericOutputSPVO);
 
			log.info(Constants.START_TIME_LOGGER, DBConstants.PROC_UPDATE_DESTINATION_CONNECTOR, Calendar.getInstance().getTime());
			results = genericSP.execute(lstGenericInputSPVO);
			log.info(Constants.RESULTS_SIZE, results.size());
			log.info(Constants.RESULTS_LOGGER, results);
			log.info(Constants.END_TIME_LOGGER,DBConstants.PROC_UPDATE_DESTINATION_CONNECTOR, Calendar.getInstance().getTime());
			if (results != null) {
				destinationConnectorRes = new BaseResponse();
				destinationConnectorRes = daoHelper.setOutReturnParams(results, destinationConnectorRes);
			}
 
		} catch (Exception e) {
			log.error("Error occurred while updating the Destination Connector : ", e);
		}
		log.info("End updateDestinationConnector method in DealDAO");
		return destinationConnectorRes;
	}
	
	@SuppressWarnings("unchecked")
	public BaseResponse deleteDestinationConnector(Integer destConnectorId) {
		
		log.info("Start deleteDestinationConnector method in DealDAO");
		
		Map<String, Object> results = null; // map
		List<GenericSPVO> lstGenericInputSPVO = null; // List Input
		List<GenericSPVO> lstGenericOutputSPVO = null; // List Output
		BaseResponse deleteDestConnResp = null;
 
		try {
 
			lstGenericInputSPVO = new ArrayList<>();
			
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_DEST_CONNECTOR_ID, 
					Types.INTEGER, destConnectorId));
			
			// Creation of Output to SP
			lstGenericOutputSPVO = daoHelper.getSpCommonOutParams();
 
			genericSP = new GenericSP(elvisJdbcTemplate, DBConstants.PROC_DELETE_DESTINATION_CONNECTOR, lstGenericInputSPVO,
					lstGenericOutputSPVO);
 
			log.info(Constants.START_TIME_LOGGER, DBConstants.PROC_DELETE_DESTINATION_CONNECTOR, Calendar.getInstance().getTime());
			results = genericSP.execute(lstGenericInputSPVO);
			log.info(Constants.RESULTS_SIZE, results.size());
			log.info(Constants.RESULTS_LOGGER, results);
			log.info(Constants.END_TIME_LOGGER,DBConstants.PROC_DELETE_DESTINATION_CONNECTOR, Calendar.getInstance().getTime());
			if(results != null) {
				deleteDestConnResp = new BaseResponse();
				deleteDestConnResp = daoHelper.setOutReturnParams(results, deleteDestConnResp);
			}
 
		} catch (Exception e) {
			log.error("Error occurred while deleting the destination Connector : ", e);
		}
		log.info("End deleteDestinationConnector method in DealDAO");
		return deleteDestConnResp;
	}
	
	@SuppressWarnings("unchecked")
	public DestinationConnectorResponse fetchDestinationConnectors(Integer pageNumber, Integer recordsPerPage) {
		
		log.info("Start fetchDestinationConnectors method in DealDAO");
		
		Map<String, Object> results = null; // map
		List<GenericSPVO> lstGenericInputSPVO = null; // List Input
		List<GenericSPVO> lstGenericOutputSPVO = null; // List Output
		DestinationConnectorResponse destinationConnectorRes = null;
 
		try {
 
			lstGenericInputSPVO = new ArrayList<>();
			Map<String, Object> resultSetIndexMap = daoHelper.getResultSetIndex(pageNumber, recordsPerPage);
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_FROM_INDEX, 
					Types.INTEGER, resultSetIndexMap.get(DBConstants.FROM_INDEX)));
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_TO_INDEX, 
					Types.INTEGER, resultSetIndexMap.get(DBConstants.TO_INDEX)));
			
			// Creation of Output to SP
			lstGenericOutputSPVO = daoHelper.getSpCommonOutParams();
			lstGenericOutputSPVO.add(
					daoHelper.setSpOutputParameter(DBConstants.OUT_RETURN_TOTAL_RECORDS, Types.INTEGER));
			lstGenericOutputSPVO.add(
					daoHelper.setSpOutputParameter(DBConstants.OUT_RETURN_DEST_CONNECTOR_LIST, OracleTypes.CURSOR,
							GenericParameterizedBeanPropertyRowMapper.newInstance(DestinationConnectorVO.class)));
 
			genericSP = new GenericSP(elvisJdbcTemplate, DBConstants.PROC_FETCH_DESTINATION_CONNECTORS, lstGenericInputSPVO,
					lstGenericOutputSPVO);
 
			log.info(Constants.START_TIME_LOGGER, DBConstants.PROC_FETCH_DESTINATION_CONNECTORS, Calendar.getInstance().getTime());
			results = genericSP.execute(lstGenericInputSPVO);
			log.info(Constants.RESULTS_SIZE, results.size());
			log.info(Constants.RESULTS_LOGGER, results);
			log.info(Constants.END_TIME_LOGGER,DBConstants.PROC_FETCH_DESTINATION_CONNECTORS, Calendar.getInstance().getTime());
			destinationConnectorRes = daoHelper.convertMapToFetchDestinationConnResObj(results);
 
		} catch (Exception e) {
			log.error("Error occurred while fetching the Destination Connectors : ", e);
		}
		log.info("End fetchDestinationConnectors method in DealDAO");
		return destinationConnectorRes;
	}
	
	@SuppressWarnings("unchecked")
	public SourceDestConnectorsResponse fetchSourceDestConnectors() {
		
		log.info("Start fetchSourceDestConnectors method in DealDAO");
		
		Map<String, Object> results = null; // map
		List<GenericSPVO> lstGenericInputSPVO = null; // List Input
		List<GenericSPVO> lstGenericOutputSPVO = null; // List Output
		SourceDestConnectorsResponse sourceDestConnectorRes = null;
 
		try {
 
			lstGenericInputSPVO = new ArrayList<>();
			
			// Creation of Output to SP
			lstGenericOutputSPVO = daoHelper.getSpCommonOutParams();
			
			lstGenericOutputSPVO.add(
					daoHelper.setSpOutputParameter(DBConstants.OUT_RETURN_SOURCE_CONNECTORS, OracleTypes.CURSOR,
							GenericParameterizedBeanPropertyRowMapper.newInstance(SourceConnectorNamesVO.class)));
			lstGenericOutputSPVO.add(
					daoHelper.setSpOutputParameter(DBConstants.OUT_RETURN_DEST_CONNECTORS, OracleTypes.CURSOR,
							GenericParameterizedBeanPropertyRowMapper.newInstance(DestinationConnectorNamesVO.class)));
			
			genericSP = new GenericSP(elvisJdbcTemplate, DBConstants.PROC_FETCH_SOURCE_DEST_CONNECTORS, lstGenericInputSPVO,
					lstGenericOutputSPVO);
 
			log.info(Constants.START_TIME_LOGGER, DBConstants.PROC_FETCH_SOURCE_DEST_CONNECTORS, Calendar.getInstance().getTime());
			results = genericSP.execute(lstGenericInputSPVO);
			log.info(Constants.RESULTS_SIZE, results.size());
			log.info(Constants.RESULTS_LOGGER, results);
			log.info(Constants.END_TIME_LOGGER,DBConstants.PROC_FETCH_SOURCE_DEST_CONNECTORS, Calendar.getInstance().getTime());
			sourceDestConnectorRes = daoHelper.convertMapToFetchSourceDestConnResObj(results);
 
		} catch (Exception e) {
			log.error("Error occurred while fetching the Source and Destination Connector names : ", e);
		}
		log.info("End fetchSourceDestConnectors method in DealDAO");
		return sourceDestConnectorRes;
	}
	
	@SuppressWarnings("unchecked")
	public CreateMigrationJobResponse updateMigrationJobDetails(MigrationJobRequest migrationJobRequest) {
		
		log.info("Start updateMigrationJobDetails method in DealDAO");
		
		Map<String, Object> results = null; // map
		List<GenericSPVO> lstGenericInputSPVO = null; // List Input
		List<GenericSPVO> lstGenericOutputSPVO = null; // List Output
		CreateMigrationJobResponse migrationDetailsResponse = null;
 
		try {
 
			lstGenericInputSPVO = new ArrayList<>();
			
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_MIGRATION_JOB_ID, 
					Types.INTEGER, migrationJobRequest.getMigrationJobId()));
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_SOURCE_CONNECTOR_ID, 
					Types.INTEGER, migrationJobRequest.getSourceConnectorId()));
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_DESTINATION_CONNECTOR_ID, 
					Types.INTEGER, migrationJobRequest.getDestinationConnectorId()));
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_JOB_DESCRIPTION, 
					Types.VARCHAR, migrationJobRequest.getJobDescription()));
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_OTCS_OBJECT_ID, 
					Types.INTEGER, migrationJobRequest.getOtcsObjectId()));
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_CSV_FILE_MIGRATION_FLAG, 
					Types.VARCHAR, migrationJobRequest.getCsvFileMigrationFlag()));
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_SOURCE_PATH, 
					Types.VARCHAR, migrationJobRequest.getSourcePath()));
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_ABSOLUTE_PAHT_IN_CSV, 
					Types.VARCHAR, migrationJobRequest.getAbsolutePathInCsv()));
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_CSV_LOCATION_PATH, 
					Types.VARCHAR, migrationJobRequest.getCsvLocationPath()));
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_JSON_METADATA_MAPPING, 
					Types.VARCHAR, migrationJobRequest.getJsonMetadataMapping()));
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_SCHEDULED_DATE_TIME, 
					Types.DATE, convertStringToSQLDate(migrationJobRequest.getScheduledDateTime())));
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_JOB_STATUS, 
					Types.VARCHAR, migrationJobRequest.getJobStatus()));
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_MODIFIED_BY, 
					Types.VARCHAR, migrationJobRequest.getModifiedBy()));
 
			// Creation of Output to SP
			lstGenericOutputSPVO = daoHelper.getSpCommonOutParams();
			
			lstGenericOutputSPVO.add(
					daoHelper.setSpOutputParameter(DBConstants.OUT_RETURN_MIGRATION_JOB_ID, Types.INTEGER));
 
			genericSP = new GenericSP(elvisJdbcTemplate, DBConstants.PROC_UPDATE_MIGRATION_JOB, lstGenericInputSPVO,
					lstGenericOutputSPVO);
 
			log.info(Constants.START_TIME_LOGGER, DBConstants.PROC_UPDATE_MIGRATION_JOB, Calendar.getInstance().getTime());
			results = genericSP.execute(lstGenericInputSPVO);
			log.info(Constants.RESULTS_SIZE, results.size());
			log.info(Constants.RESULTS_LOGGER, results);
			log.info(Constants.END_TIME_LOGGER,DBConstants.PROC_UPDATE_MIGRATION_JOB, Calendar.getInstance().getTime());
			migrationDetailsResponse = daoHelper.convertMapToUpdateMigrationJobResObj(results);
 
		} catch (Exception e) {
			log.error("Error occurred while updating Migration Job Details : ", e);
		}
		log.info("End updateMigrationJobDetails method in DealDAO");
		return migrationDetailsResponse;
	}
	
	@SuppressWarnings("unchecked")
	public BaseResponse deleteMigrationJob(Integer migrationJobId) {
		
		log.info("Start deleteMigrationJob method in DealDAO");
		
		Map<String, Object> results = null; // map
		List<GenericSPVO> lstGenericInputSPVO = null; // List Input
		List<GenericSPVO> lstGenericOutputSPVO = null; // List Output
		BaseResponse deleteMigrationJobResp = null;
 
		try {
 
			lstGenericInputSPVO = new ArrayList<>();
			
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_MIGRATION_JOB_ID, 
					Types.INTEGER, migrationJobId));
			
			// Creation of Output to SP
			lstGenericOutputSPVO = daoHelper.getSpCommonOutParams();
 
			genericSP = new GenericSP(elvisJdbcTemplate, DBConstants.PROC_DELETE_MIGRATION_JOB, lstGenericInputSPVO,
					lstGenericOutputSPVO);
 
			log.info(Constants.START_TIME_LOGGER, DBConstants.PROC_DELETE_MIGRATION_JOB, Calendar.getInstance().getTime());
			results = genericSP.execute(lstGenericInputSPVO);
			log.info(Constants.RESULTS_SIZE, results.size());
			log.info(Constants.RESULTS_LOGGER, results);
			log.info(Constants.END_TIME_LOGGER,DBConstants.PROC_DELETE_MIGRATION_JOB, Calendar.getInstance().getTime());
			if(results != null) {
				deleteMigrationJobResp = new BaseResponse();
				deleteMigrationJobResp = daoHelper.setOutReturnParams(results, deleteMigrationJobResp);
			}
 
		} catch (Exception e) {
			log.error("Error occurred while deleting the Migration Job : ", e);
		}
		log.info("End deleteMigrationJob method in DealDAO");
		return deleteMigrationJobResp;
	}
	
	@SuppressWarnings("unchecked")
	public JobAuthenticationResponse fetchMigrationJobAuthentication(Integer sourceConnectorId, Integer destinationConnectorId) {
		
		log.info("Start fetchJobDetails method in DealDAO");
		
		Map<String, Object> results = null; // map
		List<GenericSPVO> lstGenericInputSPVO = null; // List Input
		List<GenericSPVO> lstGenericOutputSPVO = null; // List Output
		JobAuthenticationResponse jobAuthenticationResponse = null;
 
		try {
 
			lstGenericInputSPVO = new ArrayList<>();
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_SOURCE_CONNECTOR_ID, 
					Types.INTEGER, sourceConnectorId));
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_DEST_CONNECTOR_ID, 
					Types.INTEGER, destinationConnectorId));
			
//			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_CONNECTOR_TYPE_ID, Types.INTEGER, connectorTypeId));
 
			// Creation of Output to SP
			lstGenericOutputSPVO = daoHelper.getSpCommonOutParams();
			lstGenericOutputSPVO.add(
					daoHelper.setSpOutputParameter(DBConstants.OUT_RETURN_JOB_AUTHENTICATION, OracleTypes.CURSOR,
							GenericParameterizedBeanPropertyRowMapper.newInstance(MigrationJobAuthenticationVO.class)));
 
			genericSP = new GenericSP(elvisJdbcTemplate, DBConstants.PROC_FETCH_MIGRATION_JOB_AUTHENTICATION, lstGenericInputSPVO,
					lstGenericOutputSPVO);
 
			log.info(Constants.START_TIME_LOGGER, DBConstants.PROC_FETCH_MIGRATION_JOB_AUTHENTICATION, Calendar.getInstance().getTime());
			results = genericSP.execute(lstGenericInputSPVO);
			log.info(Constants.RESULTS_SIZE, results.size());
			log.info(Constants.RESULTS_LOGGER, results);
			log.info(Constants.END_TIME_LOGGER,DBConstants.PROC_FETCH_MIGRATION_JOB_AUTHENTICATION, Calendar.getInstance().getTime());
			jobAuthenticationResponse = daoHelper.convertMapToFetchMigrationJobAuthResObj(results);
 
		} catch (Exception e) {
			log.error("Error occurred while fetching the fetchJobDetails : ", e);
		}
		log.info("End getSchefetchJobDetailsdulerDetails method in DealDAO");
		return jobAuthenticationResponse;
	}
	
	@SuppressWarnings("unchecked")
	public MigrationJobDetailsResponse fetchMigrationJobDetails(Integer migrationJobId, String jobStatus, Integer pageNumber, Integer recordsPerPage) {
		
		log.info("Start fetchJobDetails method in DealDAO");
		
		Map<String, Object> results = null; // map
		List<GenericSPVO> lstGenericInputSPVO = null; // List Input
		List<GenericSPVO> lstGenericOutputSPVO = null; // List Output
		MigrationJobDetailsResponse jobDetailsResponse = null;
 
		try {
 
			lstGenericInputSPVO = new ArrayList<>();
			Map<String, Object> resultSetIndexMap = daoHelper.getResultSetIndex(pageNumber, recordsPerPage);
			
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_MIGRATION_JOB_ID, 
					Types.INTEGER, migrationJobId));
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_JOB_STATUS, 
					Types.VARCHAR, jobStatus));
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_FROM_INDEX, 
					Types.INTEGER, resultSetIndexMap.get(DBConstants.FROM_INDEX)));
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_TO_INDEX, 
					Types.INTEGER, resultSetIndexMap.get(DBConstants.TO_INDEX)));
 
			// Creation of Output to SP
			lstGenericOutputSPVO = daoHelper.getSpCommonOutParams();
			lstGenericOutputSPVO.add(
					daoHelper.setSpOutputParameter(DBConstants.OUT_RETURN_TOTAL_RECORDS, Types.INTEGER));
			lstGenericOutputSPVO.add(
					daoHelper.setSpOutputParameter(DBConstants.OUT_RETURN_MIGRATION_JOB_DETAILS, OracleTypes.CURSOR,
							GenericParameterizedBeanPropertyRowMapper.newInstance(MigrationJobDetailsVO.class)));
 
			genericSP = new GenericSP(elvisJdbcTemplate, DBConstants.PROC_FETCH_MIGRATION_JOB_DETAILS, lstGenericInputSPVO,
					lstGenericOutputSPVO);
 
			log.info(Constants.START_TIME_LOGGER, DBConstants.PROC_FETCH_MIGRATION_JOB_DETAILS, Calendar.getInstance().getTime());
			results = genericSP.execute(lstGenericInputSPVO);
			log.info(Constants.RESULTS_SIZE, results.size());
			log.info(Constants.RESULTS_LOGGER, results);
			log.info(Constants.END_TIME_LOGGER,DBConstants.PROC_FETCH_MIGRATION_JOB_DETAILS, Calendar.getInstance().getTime());
			jobDetailsResponse = daoHelper.convertMapToFetchMigrationJobDetailsResObj(results);
 
		} catch (Exception e) {
			log.error("Error occurred while fetching the fetchJobDetails : ", e);
		}
		log.info("End getSchefetchJobDetailsdulerDetails method in DealDAO");
		return jobDetailsResponse;
	}
	
    @SuppressWarnings("unchecked")
    public ScheduledMigrationJobsResponse fetchScheduledMigrationJobs(Integer migrationJobId) {
            
            log.info("Start fetchScheduledMigrationJobs method in DealDAO");
            
            Map<String, Object> results = null; // map
            List<GenericSPVO> lstGenericInputSPVO = null; // List Input
            List<GenericSPVO> lstGenericOutputSPVO = null; // List Output
            ScheduledMigrationJobsResponse scheduledMigrationjosResponse = null;

            try {

                    lstGenericInputSPVO = new ArrayList<>();
                    
                    lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_MIGRATION_JOB_ID, Types.INTEGER, migrationJobId));

                    // Creation of Output to SP
                    lstGenericOutputSPVO = daoHelper.getSpCommonOutParams();
                    lstGenericOutputSPVO.add(
                                    daoHelper.setSpOutputParameter(DBConstants.OUT_RETURN_SCHEDULED_MIGRATION_JOBS, OracleTypes.CURSOR,
                                                    GenericParameterizedBeanPropertyRowMapper.newInstance(ScheduledMigrationJobsVO.class)));

                    genericSP = new GenericSP(elvisJdbcTemplate, DBConstants.PROC_FETCH_SCHEDULED_MIGRATION_JOBS, lstGenericInputSPVO,
                                    lstGenericOutputSPVO);

                    log.info(Constants.START_TIME_LOGGER, DBConstants.PROC_FETCH_SCHEDULED_MIGRATION_JOBS, Calendar.getInstance().getTime());
                    results = genericSP.execute(lstGenericInputSPVO);
                    log.info(Constants.RESULTS_SIZE, results.size());
                    log.info(Constants.RESULTS_LOGGER, results);
                    log.info(Constants.END_TIME_LOGGER,DBConstants.PROC_FETCH_SCHEDULED_MIGRATION_JOBS, Calendar.getInstance().getTime());
                    scheduledMigrationjosResponse = daoHelper.convertMapToFetchScheduledMigrationJobsResObj(results);

            } catch (Exception e) {
                    log.error("Error occurred while fetching the Scheduled Migration Jobs : ", e);
            }
            log.info("End fetchScheduledMigrationJobs method in DealDAO");
            return scheduledMigrationjosResponse;
    }

	public BaseResponse updateMigrationJobStatus(Integer migrationJobId, String jobStatus) {
		MigrationJobStatusRequest req= MigrationJobStatusRequest.builder()
				.migrationJobId(migrationJobId)
				.executionDateTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern(MM_DD_YYYY_HH_MM_SS)))
				.jobStatus(String.valueOf(jobStatus)).build();
		return updateMigrationJobStatus(req);
	}
    
    @SuppressWarnings("unchecked")
	public BaseResponse updateMigrationJobStatus(MigrationJobStatusRequest migrationJobStatusRequest) {
		
		log.info("Start updateMigrationJobDetails method in DealDAO");
		
		Map<String, Object> results = null; // map
		List<GenericSPVO> lstGenericInputSPVO = null; // List Input
		List<GenericSPVO> lstGenericOutputSPVO = null; // List Output
		BaseResponse migrationStatusResponse = null;
 
		try {
 
			lstGenericInputSPVO = new ArrayList<>();
			
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_MIGRATION_JOB_ID, 
					Types.INTEGER, migrationJobStatusRequest.getMigrationJobId()));
//			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_JOB_DESCRIPTION, 
//					Types.VARCHAR, migrationJobStatusRequest.getJobDescription()));
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_EXECUTION_DATE_TIME, 
					Types.DATE, convertStringToSQLDate(migrationJobStatusRequest.getExecutionDateTime())));
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_JOB_STATUS, 
					Types.VARCHAR, migrationJobStatusRequest.getJobStatus()));
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_MODIFIED_BY, 
					Types.VARCHAR, migrationJobStatusRequest.getModifiedBy()));
//			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_RERUN_DATE_TIME, 
//					Types.DATE, daoHelper.convertStringToSQLDate(migrationJobStatusRequest.getRerunDateTime())));
//			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_RERUN_BY, 
//					Types.VARCHAR, migrationJobStatusRequest.getRerunBy()));
 
			// Creation of Output to SP
			lstGenericOutputSPVO = daoHelper.getSpCommonOutParams();
 
			genericSP = new GenericSP(elvisJdbcTemplate, DBConstants.PROC_UPDATE_MIGRATION_JOB_STATUS, lstGenericInputSPVO,
					lstGenericOutputSPVO);
 
			log.info(Constants.START_TIME_LOGGER, DBConstants.PROC_UPDATE_MIGRATION_JOB_STATUS, Calendar.getInstance().getTime());
			results = genericSP.execute(lstGenericInputSPVO);
			log.info(Constants.RESULTS_SIZE, results.size());
			log.info(Constants.RESULTS_LOGGER, results);
			log.info(Constants.END_TIME_LOGGER,DBConstants.PROC_UPDATE_MIGRATION_JOB_STATUS, Calendar.getInstance().getTime());
			if (results != null) {
				migrationStatusResponse = new BaseResponse();
				migrationStatusResponse = daoHelper.setOutReturnParams(results, migrationStatusResponse);
			}
 
		} catch (Exception e) {
			log.error("Error occurred while updating Migration Job Details : ", e);
		}
		log.info("End updateMigrationJobDetails method in DealDAO");
		return migrationStatusResponse;
	}
	
	@SuppressWarnings("unchecked")
	public BaseResponse createJobHistoryRecord(JobHistoryReportRequest jobAuditReportRequest) {
		
		log.info("Start createJobHistoryRecord method in DealDAO");
		
		Map<String, Object> results = null; // map
		List<GenericSPVO> lstGenericInputSPVO = null; // List Input
		List<GenericSPVO> lstGenericOutputSPVO = null; // List Output
		BaseResponse baseResponse = null;
 
		try {
 
			lstGenericInputSPVO = new ArrayList<>();
			
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_MIGRATION_JOB_ID, 
					Types.INTEGER, jobAuditReportRequest.getMigrationJobId()));
            lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_JOB_DESCRIPTION,
                    Types.VARCHAR, jobAuditReportRequest.getJobDescription()));
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_SCHEDULED_DATE, 
					Types.DATE, convertStringToSQLDate(jobAuditReportRequest.getScheduledDate())));
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_JOB_STATUS, 
					Types.VARCHAR, jobAuditReportRequest.getJobStatus()));
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_JOB_START_TIME, 
					Types.DATE, convertStringToSQLDate(jobAuditReportRequest.getJobStartTime())));
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_JOB_END_TIME, 
					Types.DATE, convertStringToSQLDate(jobAuditReportRequest.getJobEndTime())));
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_JOB_DURATION, 
					Types.VARCHAR, jobAuditReportRequest.getJobDuration()));
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_TOTAL_COUNT, 
					Types.INTEGER, jobAuditReportRequest.getTotalCount()));
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_SUCCESS_COUNT, 
					Types.INTEGER, jobAuditReportRequest.getSuccessCount()));
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_FAIL_COUNT, 
					Types.INTEGER, jobAuditReportRequest.getFailCount()));
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_DUPLICATE_COUNT, 
					Types.INTEGER, jobAuditReportRequest.getDuplicateCount()));

 
			// Creation of Output to SP
			lstGenericOutputSPVO = daoHelper.getSpCommonOutParams();
 
			genericSP = new GenericSP(elvisJdbcTemplate, DBConstants.PROC_CREATE_JOB_HISTORY_REPORT, lstGenericInputSPVO,
					lstGenericOutputSPVO);
 
			log.info(Constants.START_TIME_LOGGER, DBConstants.PROC_CREATE_JOB_HISTORY_REPORT, Calendar.getInstance().getTime());
			results = genericSP.execute(lstGenericInputSPVO);
			log.info(Constants.RESULTS_SIZE, results.size());
			log.info(Constants.RESULTS_LOGGER, results);
			log.info(Constants.END_TIME_LOGGER,DBConstants.PROC_CREATE_JOB_HISTORY_REPORT, Calendar.getInstance().getTime());
			baseResponse = daoHelper.convertMapToBaseResponseObj(results);
 
		} catch (Exception e) {
			log.error("Error occurred while creating Job History Report : ", e);
		}
		log.info("End createJobHistoryRecord method in DealDAO");
		return baseResponse;
	}
	
	@SuppressWarnings("unchecked")
	public JobHistoryReportResponse fetchJobHistoryReport(Integer migrationJobId, Integer pageNumber, Integer recordsPerPage) {
		
		log.info("Start fetchJobAuditReport method in DealDAO");
		
		Map<String, Object> results = null; // map
		List<GenericSPVO> lstGenericInputSPVO = null; // List Input
		List<GenericSPVO> lstGenericOutputSPVO = null; // List Output
		JobHistoryReportResponse jobAuditReportResponse = null;
 
		try {
 
			lstGenericInputSPVO = new ArrayList<>();
			
			Map<String, Object> resultSetIndexMap = daoHelper.getResultSetIndex(pageNumber, recordsPerPage);
			
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_MIGRATION_JOB_ID, 
					Types.INTEGER, migrationJobId));
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_FROM_INDEX, 
					Types.INTEGER, resultSetIndexMap.get(DBConstants.FROM_INDEX)));
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_TO_INDEX, 
					Types.INTEGER, resultSetIndexMap.get(DBConstants.TO_INDEX)));
			
			// Creation of Output to SP
			lstGenericOutputSPVO = daoHelper.getSpCommonOutParams();
			lstGenericOutputSPVO.add(
					daoHelper.setSpOutputParameter(DBConstants.OUT_RETURN_TOTAL_RECORDS, Types.INTEGER));
			lstGenericOutputSPVO.add(
					daoHelper.setSpOutputParameter(DBConstants.OUT_RETURN_JOB_HISTORY_REPORT, OracleTypes.CURSOR,
							GenericParameterizedBeanPropertyRowMapper.newInstance(JobHistoryReportVO.class)));
 
			genericSP = new GenericSP(elvisJdbcTemplate, DBConstants.PROC_FETCH_JOB_HISTORY_REPORT, lstGenericInputSPVO,
					lstGenericOutputSPVO);
 
			log.info(Constants.START_TIME_LOGGER, DBConstants.PROC_FETCH_JOB_HISTORY_REPORT, Calendar.getInstance().getTime());
			results = genericSP.execute(lstGenericInputSPVO);
			log.info(Constants.RESULTS_SIZE, results.size());
			log.info(Constants.RESULTS_LOGGER, results);
			log.info(Constants.END_TIME_LOGGER,DBConstants.PROC_FETCH_JOB_HISTORY_REPORT, Calendar.getInstance().getTime());
			jobAuditReportResponse = daoHelper.convertMapToFetchJobHistoryReportResObj(results);
 
		} catch (Exception e) {
			log.error("Error occurred while fetching Job Audit Report : ", e);
		}
		log.info("End fetchJobAuditReport method in DealDAO");
		return jobAuditReportResponse;
	}
	
	@SuppressWarnings("unchecked")
	public BaseResponse writeReconciliationReport(List<JobReconciliationRecordsRequest> jobReconciliationRecordsList) {
		
		log.info("Start createJobReconciliationRecords method in DealDAO");
		
		Map<String, Object> results = null; // map
		List<GenericSPVO> lstGenericInputSPVO = null; // List Input
		List<GenericSPVO> lstGenericOutputSPVO = null; // List Output
		BaseResponse baseResponse = null;
 
		try {
 
			lstGenericInputSPVO = new ArrayList<>();
			
			StringBuilder reconciliationBuilder = daoHelper.setColumnStringBuilder(jobReconciliationRecordsList);
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_JOB_RECONCILIATION_LIST, 
					Types.CLOB, StringUtils.isBlank(reconciliationBuilder.toString()) ? "" : reconciliationBuilder));
 
			// Creation of Output to SP
			lstGenericOutputSPVO = daoHelper.getSpCommonOutParams();
 
			genericSP = new GenericSP(elvisJdbcTemplate, DBConstants.PROC_CREATE_JOB_RECONCILIATION_RECORDS, lstGenericInputSPVO,
					lstGenericOutputSPVO);
 
			log.info(Constants.START_TIME_LOGGER, DBConstants.PROC_CREATE_JOB_RECONCILIATION_RECORDS, Calendar.getInstance().getTime());
			results = genericSP.execute(lstGenericInputSPVO);
			log.info(Constants.RESULTS_SIZE, results.size());
			log.info(Constants.RESULTS_LOGGER, results);
			log.info(Constants.END_TIME_LOGGER,DBConstants.PROC_CREATE_JOB_RECONCILIATION_RECORDS, Calendar.getInstance().getTime());
			baseResponse = daoHelper.convertMapToBaseResponseObj(results);
 
		} catch (Exception e) {
			log.error("Error occurred while create Job Reconciliation Records : ", e);
		}
		log.info("End createJobReconciliationRecords method in DealDAO");
		return baseResponse;
	}
	
	@SuppressWarnings("unchecked")
	public JobReconciliationReportResponse fetchJobReconciliationRecords(Integer migrationJobId) {
		
		log.info("Start fetchJobReconciliationRecords method in DealDAO");
		
		Map<String, Object> results = null; // map
		List<GenericSPVO> lstGenericInputSPVO = null; // List Input
		List<GenericSPVO> lstGenericOutputSPVO = null; // List Output
		JobReconciliationReportResponse jobRecReportResponse = null;
 
		try {
 
			lstGenericInputSPVO = new ArrayList<>();
			
			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_MIGRATION_JOB_ID, 
					Types.INTEGER, migrationJobId));
			
			// Creation of Output to SP
			lstGenericOutputSPVO = daoHelper.getSpCommonOutParams();
			lstGenericOutputSPVO.add(
					daoHelper.setSpOutputParameter(DBConstants.OUT_JOB_RECONCILIATION_RECORDS, OracleTypes.CURSOR,
							GenericParameterizedBeanPropertyRowMapper.newInstance(JobReconciliationRecordsVO.class)));
 
			genericSP = new GenericSP(elvisJdbcTemplate, DBConstants.PROC_FETCH_JOB_RECONCILIATION_RECORDS, lstGenericInputSPVO,
					lstGenericOutputSPVO);
 
			log.info(Constants.START_TIME_LOGGER, DBConstants.PROC_FETCH_JOB_RECONCILIATION_RECORDS, Calendar.getInstance().getTime());
			results = genericSP.execute(lstGenericInputSPVO);
			log.info(Constants.RESULTS_SIZE, results.size());
			log.info(Constants.RESULTS_LOGGER, results);
			log.info(Constants.END_TIME_LOGGER,DBConstants.PROC_FETCH_JOB_RECONCILIATION_RECORDS, Calendar.getInstance().getTime());
			jobRecReportResponse = daoHelper.convertMapToFetchReconciliationReportResObj(results);
 
		} catch (Exception e) {
			log.error("Error occurred while fetching Job Reconciliation Records : ", e);
		}
		log.info("End fetchJobReconciliationRecords method in DealDAO");
		return jobRecReportResponse;
	}

	public MigrationJobDetailsVO createRunOnDemandMigrtaionJob(MigrationJobRequest migrationJobRequest) {
		CreateMigrationJobResponse createMigrationJobResponse = updateMigrationJobDetails(migrationJobRequest);
		MigrationJobDetailsResponse migrationJobDetailsResponse = fetchMigrationJobDetailsById(createMigrationJobResponse.getMigrationJobId());
		return migrationJobDetailsResponse.getMigrationDetailsList().get(0);
	}

	private MigrationJobDetailsResponse fetchMigrationJobDetailsById(Integer migrationJobId) {
		log.info("Start fetchJobDetails method in DealDAO");

		Map<String, Object> results = null; // map
		List<GenericSPVO> lstGenericInputSPVO = null; // List Input
		List<GenericSPVO> lstGenericOutputSPVO = null; // List Output
		MigrationJobDetailsResponse jobDetailsResponse = null;

		try {

			lstGenericInputSPVO = new ArrayList<>();

//			lstGenericInputSPVO.add(daoHelper.setSpInputParameter(DBConstants.IN_CONNECTOR_TYPE_ID, Types.INTEGER, connectorTypeId));

			// Creation of Output to SP
			lstGenericOutputSPVO = daoHelper.getSpCommonOutParams();
			lstGenericOutputSPVO.add(
					daoHelper.setSpOutputParameter(DBConstants.OUT_RETURN_MIGRATION_JOB_DETAILS, OracleTypes.CURSOR,
							GenericParameterizedBeanPropertyRowMapper.newInstance(MigrationJobDetailsVO.class)));

			genericSP = new GenericSP(elvisJdbcTemplate, DBConstants.PROC_FETCH_MIGRATION_JOB_DETAILS, lstGenericInputSPVO,
					lstGenericOutputSPVO);

			log.info(Constants.START_TIME_LOGGER, DBConstants.PROC_FETCH_MIGRATION_JOB_DETAILS, Calendar.getInstance().getTime());
			results = genericSP.execute(lstGenericInputSPVO);
			log.info(Constants.RESULTS_SIZE, results.size());
			log.info(Constants.RESULTS_LOGGER, results);
			log.info(Constants.END_TIME_LOGGER,DBConstants.PROC_FETCH_MIGRATION_JOB_DETAILS, Calendar.getInstance().getTime());
			jobDetailsResponse = daoHelper.convertMapToFetchMigrationJobDetailsResObj(results);

		} catch (Exception e) {
			log.error("Error occurred while fetching the fetchJobDetails : ", e);
		}
		log.info("End getSchefetchJobDetailsdulerDetails method in DealDAO");
		return jobDetailsResponse;
	}
}
