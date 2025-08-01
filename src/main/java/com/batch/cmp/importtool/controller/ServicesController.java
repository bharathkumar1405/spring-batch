package com.iqvia.cmp.importtool.controller;

import static com.iqvia.cmp.importtool.config.ElvisImportBatchConfig.objectMapper;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.iqvia.cmp.importtool.dao.MigrationDAO;
import com.iqvia.cmp.importtool.request.DestinationConnectorRequest;
import com.iqvia.cmp.importtool.request.JobHistoryReportRequest;
import com.iqvia.cmp.importtool.request.JobReconciliationRecordsRequest;
import com.iqvia.cmp.importtool.request.MigrationJobRequest;
import com.iqvia.cmp.importtool.request.MigrationJobStatusRequest;
import com.iqvia.cmp.importtool.request.SourceConnectorRequest;
import com.iqvia.cmp.importtool.response.BaseResponse;
import com.iqvia.cmp.importtool.response.CreateMigrationJobResponse;
import com.iqvia.cmp.importtool.response.DestinationConnectorResponse;
import com.iqvia.cmp.importtool.response.DestinationConnectorTypesResponse;
import com.iqvia.cmp.importtool.response.JobHistoryReportResponse;
import com.iqvia.cmp.importtool.response.JobReconciliationReportResponse;
import com.iqvia.cmp.importtool.response.JobAuthenticationResponse;
import com.iqvia.cmp.importtool.response.MigrationJobDetailsResponse;
import com.iqvia.cmp.importtool.response.ScheduledMigrationJobsResponse;
import com.iqvia.cmp.importtool.response.SourceConnectorResponse;
import com.iqvia.cmp.importtool.response.SourceConnectorTypesResponse;
import com.iqvia.cmp.importtool.response.SourceDestConnectorsResponse;
import com.iqvia.cmp.importtool.service.ExportService;
import com.iqvia.cmp.importtool.util.MigrationJobUtil;

import jakarta.servlet.http.HttpServletResponse;


@RestController

//@RequestMapping("/services")
public class ServicesController {

    @Autowired
    private MigrationDAO migrationDao;
    
    @Autowired
    private ExportService exportService;

    Logger log = LoggerFactory.getLogger(ServicesController.class);

    @GetMapping(value="/api/fetchSourceConnectorTypes", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> fetchSourceConnectorTypes() {
        log.info("Start: fetchSourceConnectorTypes method in ServicesController");
        SourceConnectorTypesResponse sourceConnTypesResponse = null;
        var schedulerJobDetails = "";
        HttpStatus httpStatus = null;
        try {
            sourceConnTypesResponse = migrationDao.fetchSourceConnectorTypes();
            if (sourceConnTypesResponse != null) {
                httpStatus = HttpStatus.OK;
                schedulerJobDetails = objectMapper().writeValueAsString(sourceConnTypesResponse);
            }
            else {
                httpStatus = HttpStatus.NOT_FOUND;
            }
        }
        catch(Exception e) {
            log.error("Error Occurred while fetching the Source Connector Types : ",e);
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        log.info("End: fetchSourceConnectorTypes method in ServicesController");
        return new ResponseEntity<>(schedulerJobDetails, httpStatus);
    }

    @PostMapping(value="/api/updateSourceConnector", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> updateSourceConnector(@RequestBody SourceConnectorRequest sourceConnRequest) {
        log.info("Start: updateSourceConnector method in ServicesController");
        BaseResponse updateSourceConnResp = null;
        var schedulerJobDetails = "";
        HttpStatus httpStatus = null;
        try {
            updateSourceConnResp = migrationDao.updateSourceConnector(sourceConnRequest);
            if (updateSourceConnResp != null) {
                httpStatus = HttpStatus.OK;
                var updateSourceConnectorMapper = new ObjectMapper().registerModule(new JavaTimeModule());
                schedulerJobDetails = updateSourceConnectorMapper.writeValueAsString(updateSourceConnResp);
            }
            else {
                httpStatus = HttpStatus.NOT_FOUND;
            }
        }
        catch(Exception e) {
            log.error("Error Occurred while updating the Source Connector : ",e);
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        log.info("End: updateSourceConnector method in ServicesController");
        return new ResponseEntity<>(schedulerJobDetails, httpStatus);
    }
    
    @PostMapping(value="/api/deleteSourceConnector", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> deleteSourceConnector(@RequestParam Integer sourceConnectorId) {
        log.info("Start: deleteSourceConnector method in ServicesController");
        BaseResponse deleteSourceConnResp = null;
        var sourceConnectResp = "";
        HttpStatus httpStatus = null;
        try {
            deleteSourceConnResp = migrationDao.deleteSourceConnector(sourceConnectorId);
            if (deleteSourceConnResp != null) {
                httpStatus = HttpStatus.OK;
                var deleteSourceConnectorMapper = new ObjectMapper().registerModule(new JavaTimeModule());
                sourceConnectResp = deleteSourceConnectorMapper.writeValueAsString(deleteSourceConnResp);
            }
            else {
                httpStatus = HttpStatus.NOT_FOUND;
            }
        }
        catch(Exception e) {
            log.error("Error Occurred while deleting the Source Connector : ",e);
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        log.info("End: deleteSourceConnector method in ServicesController");
        return new ResponseEntity<>(sourceConnectResp, httpStatus);
    }
    
    @GetMapping(value="/api/fetchSourceConnectors", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> fetchSourceConnectors(@RequestParam Integer pageNumber, @RequestParam Integer recordsPerPage) {
        log.info("Start: fetchSourceConnectors method in ServicesController");
        SourceConnectorResponse sourceConnResponse = null;
        var fetchSourceConnector = "";
        HttpStatus httpStatus = null;
        try {
            sourceConnResponse = migrationDao.fetchSourceConnectors(pageNumber, recordsPerPage);
            if (sourceConnResponse != null) {
                httpStatus = HttpStatus.OK;
                var updateSourceConnectorMapper = new ObjectMapper().registerModule(new JavaTimeModule());
                fetchSourceConnector = updateSourceConnectorMapper.writeValueAsString(sourceConnResponse);
            }
            else {
                httpStatus = HttpStatus.NOT_FOUND;
            }
        }
        catch(Exception e) {
            log.error("Error Occurred while fetching the Source Connectors : ",e);
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        log.info("End: fetchSourceConnectors method in ServicesController");
        return new ResponseEntity<>(fetchSourceConnector, httpStatus);
    }

    @GetMapping(value="/api/fetchDestinationConnectorTypes", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> fetchDestinationConnectorTypes() {
        log.info("Start: fetchDestinationConnectorTypes method in ServicesController");
        DestinationConnectorTypesResponse destConnTypesResponse = null;
        var fetchDestConnector = "";
        HttpStatus httpStatus = null;
        try {
            destConnTypesResponse = migrationDao.fetchDestinationConnectorTypes();
            if (destConnTypesResponse != null) {
                httpStatus = HttpStatus.OK;
                fetchDestConnector = objectMapper().writeValueAsString(destConnTypesResponse);
            }
            else {
                httpStatus = HttpStatus.NOT_FOUND;
            }
        }
        catch(Exception e) {
            log.error("Error Occurred while fetching the Destionatoin Connector Types : ",e);
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        log.info("End: fetchDestinationConnectorTypes method in ServicesController");
        return new ResponseEntity<>(fetchDestConnector, httpStatus);
    }

    @PostMapping(value="/api/updateDestinationConnector", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> updateDestinationConnector(@RequestBody DestinationConnectorRequest destinationConnRequest) {
        log.info("Start: updateDestinationConnector method in ServicesController");
        BaseResponse destinationConnResp = null;
        var updateDestConnector = "";
        HttpStatus httpStatus = null;
        try {
            destinationConnResp = migrationDao.updateDestinationConnector(destinationConnRequest);
            if (destinationConnResp != null) {
                httpStatus = HttpStatus.OK;
                var updateDestConnectorMapper = new ObjectMapper().registerModule(new JavaTimeModule());
                updateDestConnector = updateDestConnectorMapper.writeValueAsString(destinationConnResp);
            }
            else {
                httpStatus = HttpStatus.NOT_FOUND;
            }
        }
        catch(Exception e) {
            log.error("Error Occurred while updating the Destination Connector : ",e);
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        log.info("End: updateDestinationConnector method in ServicesController");
        return new ResponseEntity<>(updateDestConnector, httpStatus);
    }
    
    @PostMapping(value="/api/deleteDestinationConnector", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> deleteDestinationConnector(@RequestParam Integer destConnectorId) {
        log.info("Start: deleteDestinationConnector method in ServicesController");
        BaseResponse deleteDestConnResp = null;
        var destConnectorResp = "";
        HttpStatus httpStatus = null;
        try {
            deleteDestConnResp = migrationDao.deleteDestinationConnector(destConnectorId);
            if (deleteDestConnResp != null) {
                httpStatus = HttpStatus.OK;
                var deleteDestConnectorMapper = new ObjectMapper().registerModule(new JavaTimeModule());
                destConnectorResp = deleteDestConnectorMapper.writeValueAsString(deleteDestConnResp);
            }
            else {
                httpStatus = HttpStatus.NOT_FOUND;
            }
        }
        catch(Exception e) {
            log.error("Error Occurred while deleting the Destination Connector : ",e);
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        log.info("End: deleteDestinationConnector method in ServicesController");
        return new ResponseEntity<>(destConnectorResp, httpStatus);
    }
    
    @GetMapping(value="/api/fetchDestinationConnectors", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> fetchDestinationConnectors(@RequestParam Integer pageNumber, @RequestParam Integer recordsPerPage) {
        log.info("Start: fetchDestinationConnectors method in ServicesController");
        DestinationConnectorResponse destinationConnResponse = null;
        var fetchDestConnector = "";
        HttpStatus httpStatus = null;
        try {
            destinationConnResponse = migrationDao.fetchDestinationConnectors(pageNumber, recordsPerPage);
            if (destinationConnResponse != null) {
                httpStatus = HttpStatus.OK;
                var updateDestConnectorMapper = new ObjectMapper().registerModule(new JavaTimeModule());
                fetchDestConnector = updateDestConnectorMapper.writeValueAsString(destinationConnResponse);
            }
            else {
                httpStatus = HttpStatus.NOT_FOUND;
            }
        }
        catch(Exception e) {
            log.error("Error Occurred while fetching the Destination Connector : ",e);
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        log.info("End: fetchDestinationConnectors method in ServicesController");
        return new ResponseEntity<>(fetchDestConnector, httpStatus);
    }
    
    @GetMapping(value="/api/fetchSourceDestConnectors", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> fetchSourceDestConnectors() {
        log.info("Start: fetchSourceDestConnectors method in ServicesController");
        SourceDestConnectorsResponse sourceDestConnResponse = null;
        var sourceDestConnector = "";
        HttpStatus httpStatus = null;
        try {
            sourceDestConnResponse = migrationDao.fetchSourceDestConnectors();
            if (sourceDestConnResponse != null) {
                httpStatus = HttpStatus.OK;
                var sourceDestConnectorMapper = new ObjectMapper().registerModule(new JavaTimeModule());
                sourceDestConnector = sourceDestConnectorMapper.writeValueAsString(sourceDestConnResponse);
            }
            else {
                httpStatus = HttpStatus.NOT_FOUND;
            }
        }
        catch(Exception e) {
            log.error("Error Occurred while fetching the Source and Destination Connectors : ",e);
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        log.info("End: fetchSourceDestConnectors method in ServicesController");
        return new ResponseEntity<>(sourceDestConnector, httpStatus);
    }

    @PostMapping(value="/api/updateMigrationJobDetails", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> updateMigrationJobDetails(@RequestBody MigrationJobRequest schedulerJobRequest) {
        log.info("Start: updateMigrationJobDetails method in ServicesController");
        CreateMigrationJobResponse createschedulerJobResponse = null;
        var updateMigrationJob = "";
        HttpStatus httpStatus = null;
        try {
            createschedulerJobResponse = migrationDao.updateMigrationJobDetails(schedulerJobRequest);
            if (createschedulerJobResponse != null) {
                httpStatus = HttpStatus.OK;
                var updateSchedulerJobMapper = new ObjectMapper().registerModule(new JavaTimeModule());
                updateMigrationJob = updateSchedulerJobMapper.writeValueAsString(createschedulerJobResponse);
            }
            else {
                httpStatus = HttpStatus.NOT_FOUND;
            }
        }
        catch(Exception e) {
            log.error("Error Occurred while updating the Migration Job Details : ",e);
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        log.info("End: updateMigrationJobDetails method in ServicesController");
        return new ResponseEntity<>(updateMigrationJob, httpStatus);
    }
    
    @PostMapping(value="/api/deleteMigrationJob", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> deleteMigrationJob(@RequestParam Integer migrationJobId) {
        log.info("Start: deleteMigrationJob method in ServicesController");
        BaseResponse deleteMigrationJobConnResp = null;
        var migrationJob = "";
        HttpStatus httpStatus = null;
        try {
            deleteMigrationJobConnResp = migrationDao.deleteMigrationJob(migrationJobId);
            if (deleteMigrationJobConnResp != null) {
                httpStatus = HttpStatus.OK;
                var migrationJobMapper = new ObjectMapper().registerModule(new JavaTimeModule());
                migrationJob = migrationJobMapper.writeValueAsString(deleteMigrationJobConnResp);
            }
            else {
                httpStatus = HttpStatus.NOT_FOUND;
            }
        }
        catch(Exception e) {
            log.error("Error Occurred while deleting the Migration Job : ",e);
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        log.info("End: deleteMigrationJob method in ServicesController");
        return new ResponseEntity<>(migrationJob, httpStatus);
    }
    
    @GetMapping(value="/api/fetchMigrationJobAuthentication", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> fetchMigrationJobAuthentication(@RequestParam Integer sourceConnectorId,
    		@RequestParam Integer destinationConnectorId) {
        log.info("Start: fetchMigrationJobAuthentication method in ServicesController");
        JobAuthenticationResponse migrationJobAuthResponse = null;
        var fetchMigrationJobAuth = "";
        HttpStatus httpStatus = null;
        try {
            migrationJobAuthResponse = migrationDao.fetchMigrationJobAuthentication(sourceConnectorId, destinationConnectorId);
            if (migrationJobAuthResponse != null) {
                httpStatus = HttpStatus.OK;
                var schedulerJobDeailsMapper = new ObjectMapper().registerModule(new JavaTimeModule());
                fetchMigrationJobAuth = schedulerJobDeailsMapper.writeValueAsString(migrationJobAuthResponse);
            }
            else {
                httpStatus = HttpStatus.NOT_FOUND;
            }
        }
        catch(Exception e) {
            log.error("Error Occurred while fetching the Migration job Authentication : ",e);
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        log.info("End: fetchMigrationJobAuthentication method in ServicesController");
        return new ResponseEntity<>(fetchMigrationJobAuth, httpStatus);
    }

    @GetMapping(value="/api/fetchMigrationJobDetails", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> fetchMigrationJobDetails(@RequestParam(required = false) String migrationJobId, @RequestParam(required = false) String jobStatus, 
    		@RequestParam(required = false) Integer pageNumber, @RequestParam(required = false) Integer recordsPerPage) {
        log.info("Start: fetchMigrationJobDetails method in ServicesController");
        MigrationJobDetailsResponse schedulerJobDetailsResponse = null;
        var migrationJobDetails = "";
        HttpStatus httpStatus = null;
        try {
            schedulerJobDetailsResponse = migrationDao.fetchMigrationJobDetails(MigrationJobUtil.stringToInteger(migrationJobId),
            		jobStatus, pageNumber, recordsPerPage);
            if (schedulerJobDetailsResponse != null) {
                httpStatus = HttpStatus.OK;
                var schedulerJobDeailsMapper = new ObjectMapper().registerModule(new JavaTimeModule());
                migrationJobDetails = schedulerJobDeailsMapper.writeValueAsString(schedulerJobDetailsResponse);
            }
            else {
                httpStatus = HttpStatus.NOT_FOUND;
            }
        }
        catch(Exception e) {
            log.error("Error Occurred while fetching the Migration job Details : ",e);
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        log.info("End: fetchMigrationJobDetails method in ServicesController");
        return new ResponseEntity<>(migrationJobDetails, httpStatus);
    }
    
    @GetMapping(value="/api/fetchScheduledMigrationJobs", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> fetchScheduledMigrationJobs(@RequestParam String migrationJobId) {
        log.info("Start: fetchScheduledMigrationJobs method in ServicesController");
        ScheduledMigrationJobsResponse schedulerMigrationJobsResponse = null;
        var fetchScheduledJobDetails = "";
        HttpStatus httpStatus = null;
        try {
            schedulerMigrationJobsResponse = migrationDao.fetchScheduledMigrationJobs(MigrationJobUtil.stringToInteger(migrationJobId));
            if (schedulerMigrationJobsResponse != null) {
                httpStatus = HttpStatus.OK;
                var schedulerJobDeailsMapper = new ObjectMapper().registerModule(new JavaTimeModule());
                fetchScheduledJobDetails = schedulerJobDeailsMapper.writeValueAsString(schedulerMigrationJobsResponse);
            }
            else {
                httpStatus = HttpStatus.NOT_FOUND;
            }
        }
        catch(Exception e) {
            log.error("Error Occurred while fetching the Scheduled Migration jobs : ",e);
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        log.info("End: fetchScheduledMigrationJobs method in ServicesController");
        return new ResponseEntity<>(fetchScheduledJobDetails, httpStatus);
    }
    
    @PostMapping(value="/api/updateMigrationJobStatus", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> updateMigrationJobStatus(@RequestBody MigrationJobStatusRequest migrationJobStatusRequest) {
        log.info("Start: updateMigrationJobStatus method in ServicesController");
        BaseResponse migrationJobStatusResponse = null;
        var updateMigrationJobDetails = "";
        HttpStatus httpStatus = null;
        try {
            migrationJobStatusResponse = migrationDao.updateMigrationJobStatus(migrationJobStatusRequest);
            if (migrationJobStatusResponse != null) {
                httpStatus = HttpStatus.OK;
                updateMigrationJobDetails = objectMapper().writeValueAsString(migrationJobStatusResponse);
            }
            else {
                httpStatus = HttpStatus.NOT_FOUND;
            }
        }
        catch(Exception e) {
            log.error("Error Occurred while updating the Migration Job Status : ",e);
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        log.info("End: updateMigrationJobStatus method in ServicesController");
        return new ResponseEntity<>(updateMigrationJobDetails, httpStatus);
    }

    @PostMapping(value="/api/createJobHistoryRecord", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> createJobHistoryRecord(@RequestBody JobHistoryReportRequest jobHistoryReportRequest) {
        log.info("Start: createJobHistoryRecord method in ServicesController");
        BaseResponse baseResponse = null;
        var createJobHistroy = "";
        HttpStatus httpStatus = null;
        try {
            baseResponse = migrationDao.createJobHistoryRecord(jobHistoryReportRequest);
            if (baseResponse != null) {
                httpStatus = HttpStatus.OK;
                createJobHistroy = objectMapper().writeValueAsString(baseResponse);
            }
            else {
                httpStatus = HttpStatus.NOT_FOUND;
            }
        }
        catch(Exception e) {
            log.error("Error Occurred while creating the Job History record : ",e);
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        log.info("End: createJobHistoryRecord method in ServicesController");
        return new ResponseEntity<>(createJobHistroy, httpStatus);
    }

    @GetMapping(value="/api/fetchJobHistoryReport", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> fetchJobHistoryReport(@RequestParam(required = true) Integer migrationJobId, 
    		@RequestParam(required = false) Integer pageNumber, @RequestParam(required = false) Integer recordsPerPage) {
        log.info("Start: fetchJobHistoryReport method in ServicesController");
        JobHistoryReportResponse jobHistoryReportResponse = null;
        var fetchJobHistory = "";
        HttpStatus httpStatus = null;
        try {
            jobHistoryReportResponse = migrationDao.fetchJobHistoryReport(migrationJobId, pageNumber, recordsPerPage);
            if (jobHistoryReportResponse != null) {
                httpStatus = HttpStatus.OK;
                var JobAuditReportInfoMapper = new ObjectMapper().registerModule(new JavaTimeModule());
                fetchJobHistory = JobAuditReportInfoMapper.writeValueAsString(jobHistoryReportResponse);
            }
            else {
                httpStatus = HttpStatus.NOT_FOUND;
            }
        }
        catch(Exception e) {
            log.error("Error Occurred while fetching the Job History Details : ",e);
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        log.info("End: fetchJobHistoryReport method in ServicesController");
        return new ResponseEntity<>(fetchJobHistory, httpStatus);
    }
    
    @PostMapping(value="/api/createJobReconciliationRecords", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> createJobReconciliationRecords(@RequestBody List<JobReconciliationRecordsRequest> jobReconciliationRequest) {
        log.info("Start: createJobReconciliationRecords method in ServicesController");
        BaseResponse baseResponse = null;
        var createJobReconRecords = "";
        HttpStatus httpStatus = null;
        try {
            baseResponse = migrationDao.writeReconciliationReport(jobReconciliationRequest);
            if (baseResponse != null) {
                httpStatus = HttpStatus.OK;
                createJobReconRecords = objectMapper().writeValueAsString(baseResponse);
            }
            else {
                httpStatus = HttpStatus.NOT_FOUND;
            }
        }
        catch(Exception e) {
            log.error("Error Occurred while creating the Job Reconciliation records : ",e);
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        log.info("End: createJobReconciliationRecords method in ServicesController");
        return new ResponseEntity<>(createJobReconRecords, httpStatus);
    }

    @GetMapping(value="/api/fetchJobReconciliationRecords", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> fetchJobReconciliationRecords(HttpServletResponse servletResponse, @RequestParam Integer migrationJobId) {
        log.info("Start: fetchJobReconciliationRecords method in ServicesController");
        JobReconciliationReportResponse jobRecReportResponse = null;
        try {
        	servletResponse.setContentType("text/csv");
        	servletResponse.setCharacterEncoding(StandardCharsets.UTF_8.name());
        	servletResponse.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"ReconciliationReport.csv\"");
            jobRecReportResponse = migrationDao.fetchJobReconciliationRecords(migrationJobId);
            if (jobRecReportResponse != null) {
                exportService.writeToCsv(jobRecReportResponse.getJobReconciliationRecordsList(), servletResponse.getWriter());
            }
        }
        catch(Exception e) {
            log.error("Error Occurred while fetching the Job Reconciliation Records : ",e);
        }
        log.info("End: fetchJobReconciliationRecords method in ServicesController");
        return ResponseEntity.ok().build();
    }
}