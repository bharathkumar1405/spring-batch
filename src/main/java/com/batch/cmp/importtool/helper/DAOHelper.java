package com.iqvia.cmp.importtool.helper;

import com.iqvia.cmp.importtool.request.JobReconciliationRecordsRequest;
import com.iqvia.cmp.importtool.response.*;
import com.iqvia.cmp.importtool.util.Constants;
import com.iqvia.cmp.importtool.util.DBConstants;
import com.iqvia.cmp.importtool.vo.*;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.NumberUtils;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.iqvia.cmp.importtool.service.PasswordEncryptionService.decrypt;
import static org.apache.commons.lang3.ObjectUtils.defaultIfNull;

@Component
public class DAOHelper {

    private static Logger log = LoggerFactory.getLogger(DAOHelper.class);

    public GenericSPVO setSpInputParameter(String paramName, Integer paramType, Object paramValue) {
        var genericInputSPVO = new GenericSPVO();
        genericInputSPVO.setParameterName(paramName);
        genericInputSPVO.setParameterType(paramType);
        genericInputSPVO.setParameterValue(paramValue);
        return genericInputSPVO;
    }

    public GenericSPVO setSpOutputParameter(String paramName, Integer paramType) {
        var genericOutputSPVO = new GenericSPVO();
        genericOutputSPVO.setParameterName(paramName);
        genericOutputSPVO.setParameterType(paramType);
        return genericOutputSPVO;
    }

    public GenericSPVO setSpOutputParameter(String paramName, Integer paramType, Object paramCursorMapper) {
        var genericOutputSPVO = new GenericSPVO();
        genericOutputSPVO.setParameterName(paramName);
        genericOutputSPVO.setParameterType(paramType);
        if(null != paramCursorMapper)
            genericOutputSPVO.setParameterCursorMapper(paramCursorMapper);
        return genericOutputSPVO;
    }

    public static String replaceMultiSpacesToOneSpace(String input) {
        return input.replaceAll("\\s{2,0}", " ").trim();
    }

    public List<GenericSPVO> getSpCommonOutParams() {
        List<GenericSPVO> lstGenericOutputSPVO = new ArrayList<>();
        lstGenericOutputSPVO.add(setSpOutputParameter(DBConstants.OUT_RETURN_STATUS, Types.VARCHAR));
        lstGenericOutputSPVO.add(setSpOutputParameter(DBConstants.OUT_RETURN_CODE, Types.INTEGER));
        lstGenericOutputSPVO.add(setSpOutputParameter(DBConstants.OUT_RETURN_MESSAGE, Types.VARCHAR));
        return lstGenericOutputSPVO;
    }

    /**
     * Method fetchPrintStackTrace.
     * @param e Exception

     * @return String */
    public static String fetchPrintStackTrace(Exception e)
    {

        StringWriter errors = null;
        String printStackTrace = null;
        PrintWriter pw = null;
        try{
            errors = new StringWriter();
            pw = new PrintWriter(errors);
            e.printStackTrace(pw);
            printStackTrace  = errors.toString();

            return printStackTrace;


        }catch(Exception e1){

            log.error("Error: {}", DAOHelper.fetchPrintStackTrace(e1));

        }finally{

            if(pw!=null){
                pw.close();
            }

            if(errors!=null){
                try {
                    errors.close();
                } catch (IOException e1) {
                    log.error("Error: {}", DAOHelper.fetchPrintStackTrace(e1));
                }
            }
        }

        return null;

    }
    
    public Map<String, Object> getResultSetIndex(Integer pageNumber, Integer recordsInPage) {
    	Map<String, Object> resultSetIndexMap = new HashMap<>();
    	if(pageNumber.intValue() <= 0 || recordsInPage.intValue() <= 0) {
            throw new IllegalArgumentException("invalid page number or records in page" + pageNumber + "," + recordsInPage);
        }
    	int fromIndex = (pageNumber - 1) * recordsInPage;
    	resultSetIndexMap.put("fromIndex", fromIndex+1);
    	int toIndex = fromIndex + recordsInPage;
    	resultSetIndexMap.put("toIndex", toIndex);
    	return resultSetIndexMap;
    }
    
    public StringBuilder setColumnStringBuilder(List<JobReconciliationRecordsRequest> columnFieldList) {
		 StringBuilder columnBuilder = new StringBuilder();
		 if (null != columnFieldList) {
			 for (int index = 0; index < columnFieldList.size(); index++) {
				 JobReconciliationRecordsRequest jobReconciliationRecordsReq = columnFieldList.get(index);
				 
				 columnBuilder.append(jobReconciliationRecordsReq.getMigrationJobId().toString()).append("!")
					 .append(defaultIfNull(jobReconciliationRecordsReq.getMigrationVersionId(),0)).append("!")
					 .append(jobReconciliationRecordsReq.getFilePath()).append("!")
					 .append(jobReconciliationRecordsReq.getFileName()).append("!")
					 .append(jobReconciliationRecordsReq.getDocumentTitle()).append("!")
					 .append(jobReconciliationRecordsReq.getOtcsVersionId()).append("!")
					 .append(defaultIfNull(jobReconciliationRecordsReq.getOtcsObjectId(),-1)).append("!")
					 .append(defaultIfNull(jobReconciliationRecordsReq.getCategoryId(),-1) ).append("!")
					 .append(jobReconciliationRecordsReq.getAttributeMetadata()).append("!")
					 .append(defaultIfNull(jobReconciliationRecordsReq.getFailureReason(),"")
                             .replace("'","")).append("!");
				 
				 columnBuilder.append("$");
			 }
		 }
		 return columnBuilder;
	 }

    public BaseResponse setOutReturnParams(Map<String, Object> resultMap, BaseResponse baseResponse) {
        if (baseResponse != null) {
            if (null != resultMap.get(DBConstants.OUT_RETURN_STATUS))
                baseResponse.setStatus(resultMap.get(DBConstants.OUT_RETURN_STATUS).toString());
            if (null != resultMap.get(DBConstants.OUT_RETURN_CODE))
                baseResponse.setErrorCode(resultMap.get(DBConstants.OUT_RETURN_CODE).toString());
            if (null != resultMap.get(DBConstants.OUT_RETURN_MESSAGE))
                baseResponse.setMessage(resultMap.get(DBConstants.OUT_RETURN_MESSAGE).toString());
        }
        return baseResponse;
    }

    @SuppressWarnings("unchecked")
    public SourceConnectorTypesResponse convertMapToFetchSourceConnTypesResObj(Map<String, Object> sourceConnTypesResultMap) {
        var sourceConnTypesResponse = new SourceConnectorTypesResponse();
        if (sourceConnTypesResultMap != null) {
            BaseResponse baseResponse = new BaseResponse();
            baseResponse = setOutReturnParams(sourceConnTypesResultMap, baseResponse);
            sourceConnTypesResponse.setStatus(baseResponse.getStatus());
            sourceConnTypesResponse.setErrorCode(baseResponse.getErrorCode());
            sourceConnTypesResponse.setMessage(baseResponse.getMessage());

            if (null != sourceConnTypesResultMap.get(DBConstants.OUT_RETURN_SOURCE_CONNECTOR_TYPES)) {
                List<SourceConnectorTypesVO> sourceConnTypesList = (List<SourceConnectorTypesVO>) sourceConnTypesResultMap.get(DBConstants.OUT_RETURN_SOURCE_CONNECTOR_TYPES);
                sourceConnTypesResponse.setSourceConnectorTypesList(sourceConnTypesList);
            }
        }
        return sourceConnTypesResponse;
    }

    @SuppressWarnings("unchecked")
    public SourceConnectorResponse convertMapToFetchSourceConnResObj(Map<String, Object> sourceConnTypesResultMap) {
        var sourceConnResponse = new SourceConnectorResponse();
        if (sourceConnTypesResultMap != null) {
            BaseResponse baseResponse = new BaseResponse();
            baseResponse = setOutReturnParams(sourceConnTypesResultMap, baseResponse);
            sourceConnResponse.setStatus(baseResponse.getStatus());
            sourceConnResponse.setErrorCode(baseResponse.getErrorCode());
            sourceConnResponse.setMessage(baseResponse.getMessage());

            if (null != sourceConnTypesResultMap.get(DBConstants.OUT_RETURN_TOTAL_RECORDS)) {
            	sourceConnResponse.setTotalRecords(Integer.parseInt(sourceConnTypesResultMap.get(DBConstants.OUT_RETURN_TOTAL_RECORDS).toString()));
            }
            if (null != sourceConnTypesResultMap.get(DBConstants.OUT_RETURN_SOURCE_CONNECTORS_LIST)) {
                sourceConnResponse.setSourceConnectorsList(
                        (List<SourceConnectorVO>) sourceConnTypesResultMap.get(DBConstants.OUT_RETURN_SOURCE_CONNECTORS_LIST));
                sourceConnResponse.getSourceConnectorsList()
                        .forEach(sourceConnector ->{
                            String pass=sourceConnector.getSourcePassword();
                            pass= StringUtils.isNotBlank(pass)?decrypt(sourceConnector.getSourcePassword()):pass;
                            sourceConnector.setSourcePassword(pass);
                        });
            }
        }
        return sourceConnResponse;
    }

    @SuppressWarnings("unchecked")
    public DestinationConnectorTypesResponse convertMapToFetchDestConnTypesResObj(Map<String, Object> destConnTypesResultMap) {
        var destConnTypesResponse = new DestinationConnectorTypesResponse();
        if (destConnTypesResultMap != null) {
            BaseResponse baseResponse = new BaseResponse();
            baseResponse = setOutReturnParams(destConnTypesResultMap, baseResponse);
            destConnTypesResponse.setStatus(baseResponse.getStatus());
            destConnTypesResponse.setErrorCode(baseResponse.getErrorCode());
            destConnTypesResponse.setMessage(baseResponse.getMessage());
            if (null != destConnTypesResultMap.get(DBConstants.OUT_RETURN_DESTINATION_CONNECTOR_TYPES)) {
                List<DestinationConnectorTypesVO> destConnTypesList = (List<DestinationConnectorTypesVO>) destConnTypesResultMap.get(DBConstants.OUT_RETURN_DESTINATION_CONNECTOR_TYPES);
                destConnTypesResponse.setDestinationConnectorTypesList(destConnTypesList);
            }
        }
        return destConnTypesResponse;
    }

    @SuppressWarnings("unchecked")
    public DestinationConnectorResponse convertMapToFetchDestinationConnResObj(Map<String, Object> fetchDestConnTypesResultMap) {
        var destinationConnResponse = new DestinationConnectorResponse();
        if (fetchDestConnTypesResultMap != null) {
            BaseResponse baseResponse = new BaseResponse();
            baseResponse = setOutReturnParams(fetchDestConnTypesResultMap, baseResponse);
            destinationConnResponse.setStatus(baseResponse.getStatus());
            destinationConnResponse.setErrorCode(baseResponse.getErrorCode());
            destinationConnResponse.setMessage(baseResponse.getMessage());

            if (null != fetchDestConnTypesResultMap.get(DBConstants.OUT_RETURN_TOTAL_RECORDS)) {
            	destinationConnResponse.setTotalRecords(Integer.parseInt(fetchDestConnTypesResultMap.get(DBConstants.OUT_RETURN_TOTAL_RECORDS).toString()));
            }
            if (null != fetchDestConnTypesResultMap.get(DBConstants.OUT_RETURN_DEST_CONNECTOR_LIST)) {
                destinationConnResponse.setDestinationConnectorsList(
                        (List<DestinationConnectorVO>) fetchDestConnTypesResultMap.get(DBConstants.OUT_RETURN_DEST_CONNECTOR_LIST));
                destinationConnResponse.getDestinationConnectorsList()
                        .forEach(destinationConnector ->{
                            String pass=destinationConnector.getDestPassword();
                            pass= StringUtils.isNotBlank(pass)?decrypt(destinationConnector.getDestPassword()):pass;
                            destinationConnector.setDestPassword(pass);
                        });
            }
        }
        return destinationConnResponse;
    }
    
    @SuppressWarnings("unchecked")
    public SourceDestConnectorsResponse convertMapToFetchSourceDestConnResObj(Map<String, Object> fetchSourceDestConnResultMap) {
        var sourceDestConnResponse = new SourceDestConnectorsResponse();
        if (fetchSourceDestConnResultMap != null) {
            BaseResponse baseResponse = new BaseResponse();
            baseResponse = setOutReturnParams(fetchSourceDestConnResultMap, baseResponse);
            sourceDestConnResponse.setStatus(baseResponse.getStatus());
            sourceDestConnResponse.setErrorCode(baseResponse.getErrorCode());
            sourceDestConnResponse.setMessage(baseResponse.getMessage());

            if (null != fetchSourceDestConnResultMap.get(DBConstants.OUT_RETURN_SOURCE_CONNECTORS)) {
            	sourceDestConnResponse.setSourceConnectors((List<SourceConnectorNamesVO>) fetchSourceDestConnResultMap.get(DBConstants.OUT_RETURN_SOURCE_CONNECTORS));
            }
            if (null != fetchSourceDestConnResultMap.get(DBConstants.OUT_RETURN_DEST_CONNECTORS)) {
            	sourceDestConnResponse.setDestinationConnectors((List<DestinationConnectorNamesVO>) fetchSourceDestConnResultMap.get(DBConstants.OUT_RETURN_DEST_CONNECTORS));
            }
        }
        return sourceDestConnResponse;
    }

    public CreateMigrationJobResponse convertMapToUpdateMigrationJobResObj(Map<String, Object> migrationDetailsResultMap) {
        var MigrationDetailsResponse = new CreateMigrationJobResponse();
        if (migrationDetailsResultMap != null) {
            BaseResponse baseResponse = new BaseResponse();
            baseResponse = setOutReturnParams(migrationDetailsResultMap, baseResponse);
            MigrationDetailsResponse.setStatus(baseResponse.getStatus());
            MigrationDetailsResponse.setErrorCode(baseResponse.getErrorCode());
            MigrationDetailsResponse.setMessage(baseResponse.getMessage());
            if (null != migrationDetailsResultMap.get(DBConstants.OUT_RETURN_MIGRATION_JOB_ID))
                MigrationDetailsResponse.setMigrationJobId(Integer.parseInt(migrationDetailsResultMap.get(DBConstants.OUT_RETURN_MIGRATION_JOB_ID).toString()));
        }
        return MigrationDetailsResponse;
    }
    
    @SuppressWarnings("unchecked")
    public JobAuthenticationResponse convertMapToFetchMigrationJobAuthResObj(Map<String, Object> migrationDetailsResultMap) {
        JobAuthenticationResponse migrationJobAuthResp = new JobAuthenticationResponse();
        if (migrationDetailsResultMap != null) {
            BaseResponse baseResponse = new BaseResponse();
            baseResponse = setOutReturnParams(migrationDetailsResultMap, baseResponse);
            migrationJobAuthResp.setStatus(baseResponse.getStatus());
            migrationJobAuthResp.setErrorCode(baseResponse.getErrorCode());
            migrationJobAuthResp.setMessage(baseResponse.getMessage());
            if (null != migrationDetailsResultMap.get(DBConstants.OUT_RETURN_JOB_AUTHENTICATION)) {
            	Optional<MigrationJobAuthenticationVO> authOptional = 
            			((List<MigrationJobAuthenticationVO>) migrationDetailsResultMap
            					.get(DBConstants.OUT_RETURN_JOB_AUTHENTICATION)).stream().findFirst();
                MigrationJobAuthenticationVO migrationJobAuthenticationVO =  authOptional.orElse(null);
                if(migrationJobAuthenticationVO !=null){
                    migrationJobAuthenticationVO.setSourcePassword(decrypt(migrationJobAuthenticationVO.getSourcePassword()));
                    migrationJobAuthenticationVO.setDestinationPassword(decrypt(migrationJobAuthenticationVO.getDestinationPassword()));
                }
            	migrationJobAuthResp.setMigrationJobAuthentication(migrationJobAuthenticationVO);
            }
        }
        return migrationJobAuthResp;
    }

    @SuppressWarnings("unchecked")
    public MigrationJobDetailsResponse convertMapToFetchMigrationJobDetailsResObj(Map<String, Object> migrationDetailsResultMap) {
        var MigrationDetailsResponse = new MigrationJobDetailsResponse();
        if (migrationDetailsResultMap != null) {
            BaseResponse baseResponse = new BaseResponse();
            baseResponse = setOutReturnParams(migrationDetailsResultMap, baseResponse);
            MigrationDetailsResponse.setStatus(baseResponse.getStatus());
            MigrationDetailsResponse.setErrorCode(baseResponse.getErrorCode());
            MigrationDetailsResponse.setMessage(baseResponse.getMessage());
            
            if (null != migrationDetailsResultMap.get(DBConstants.OUT_RETURN_TOTAL_RECORDS)) {
            	MigrationDetailsResponse.setTotalRecords(Integer.parseInt(migrationDetailsResultMap.get(DBConstants.OUT_RETURN_TOTAL_RECORDS).toString()));
            }
            if (null != migrationDetailsResultMap.get(DBConstants.OUT_RETURN_MIGRATION_JOB_DETAILS)) {
                List<MigrationJobDetailsVO> migrationJobDetailsList = (List<MigrationJobDetailsVO>) migrationDetailsResultMap.get(DBConstants.OUT_RETURN_MIGRATION_JOB_DETAILS);
                MigrationDetailsResponse.setMigrationDetailsList(migrationJobDetailsList);
            }
        }
        return MigrationDetailsResponse;
    }
    
    @SuppressWarnings("unchecked")
    public ScheduledMigrationJobsResponse convertMapToFetchScheduledMigrationJobsResObj(Map<String, Object> migrationDetailsResultMap) {
        var ScheduledMigrationJobsResponse = new ScheduledMigrationJobsResponse();
        if (migrationDetailsResultMap != null) {
            BaseResponse baseResponse = new BaseResponse();
            baseResponse = setOutReturnParams(migrationDetailsResultMap, baseResponse);
            ScheduledMigrationJobsResponse.setStatus(baseResponse.getStatus());
            ScheduledMigrationJobsResponse.setErrorCode(baseResponse.getErrorCode());
            ScheduledMigrationJobsResponse.setMessage(baseResponse.getMessage());
            if (null != migrationDetailsResultMap.get(DBConstants.OUT_RETURN_SCHEDULED_MIGRATION_JOBS)) {
                List<ScheduledMigrationJobsVO> migrationJobDetailsList = (List<ScheduledMigrationJobsVO>) migrationDetailsResultMap.get(DBConstants.OUT_RETURN_SCHEDULED_MIGRATION_JOBS);
                ScheduledMigrationJobsResponse.setScheduledMigrationJobs(migrationJobDetailsList);
            }
        }
        return ScheduledMigrationJobsResponse;
    }

    public BaseResponse convertMapToBaseResponseObj(Map<String, Object> jobAuditReportResultMap) {
        var baseResponse = new BaseResponse();
        if (jobAuditReportResultMap != null) {

            baseResponse = setOutReturnParams(jobAuditReportResultMap, baseResponse);
        }
        return baseResponse;
    }

    @SuppressWarnings("unchecked")
    public JobHistoryReportResponse convertMapToFetchJobHistoryReportResObj(Map<String, Object> fetchJobHistoryReportResultMap) {
        var jobHistoryReportResponse = new JobHistoryReportResponse();
        if (fetchJobHistoryReportResultMap != null) {
            BaseResponse baseResponse = new BaseResponse();
            baseResponse = setOutReturnParams(fetchJobHistoryReportResultMap, baseResponse);
            jobHistoryReportResponse.setStatus(baseResponse.getStatus());
            jobHistoryReportResponse.setErrorCode(baseResponse.getErrorCode());
            jobHistoryReportResponse.setMessage(baseResponse.getMessage());
            
            if (null != fetchJobHistoryReportResultMap.get(DBConstants.OUT_RETURN_TOTAL_RECORDS)) {
            	jobHistoryReportResponse.setTotalRecords(Integer.parseInt(fetchJobHistoryReportResultMap.get(DBConstants.OUT_RETURN_TOTAL_RECORDS).toString()));
            }
            
            if (null != fetchJobHistoryReportResultMap.get(DBConstants.OUT_RETURN_JOB_HISTORY_REPORT)) {
                List<JobHistoryReportVO> jobAuditReportList = (List<JobHistoryReportVO>) fetchJobHistoryReportResultMap.get(DBConstants.OUT_RETURN_JOB_HISTORY_REPORT);
                jobHistoryReportResponse.setJobHistoryReportList(jobAuditReportList);
            }
        }
        return jobHistoryReportResponse;
    }
    
    @SuppressWarnings("unchecked")
    public JobReconciliationReportResponse convertMapToFetchReconciliationReportResObj(Map<String, Object> fetchJobAuditReportResultMap) {
        var jobRecReportResponse = new JobReconciliationReportResponse();
        if (fetchJobAuditReportResultMap != null) {
            BaseResponse baseResponse = new BaseResponse();
            baseResponse = setOutReturnParams(fetchJobAuditReportResultMap, baseResponse);
            jobRecReportResponse.setStatus(baseResponse.getStatus());
            jobRecReportResponse.setErrorCode(baseResponse.getErrorCode());
            jobRecReportResponse.setMessage(baseResponse.getMessage());
            if (null != fetchJobAuditReportResultMap.get(DBConstants.OUT_JOB_RECONCILIATION_RECORDS)) {
                List<JobReconciliationRecordsVO> jobReconciliationReportList = (List<JobReconciliationRecordsVO>) fetchJobAuditReportResultMap.get(DBConstants.OUT_JOB_RECONCILIATION_RECORDS);
                jobRecReportResponse.setJobReconciliationRecordsList(jobReconciliationReportList);
            }
        }
        return jobRecReportResponse;
    }
}