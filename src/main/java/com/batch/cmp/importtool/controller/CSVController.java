package com.iqvia.cmp.importtool.controller;

import com.iqvia.cmp.importtool.util.CsvFileReadUtil;
import com.iqvia.cmp.importtool.vo.MigrationJobRequestItem;
import com.iqvia.cmp.importtool.vo.ScheduledMigrationJobsVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import static com.iqvia.cmp.importtool.config.ElvisImportBatchConfig.objectMapper;
import static com.iqvia.cmp.importtool.util.Constants.CSV_HEADERS_MAPPING;

@RestController
public class CSVController {

    Logger log = LoggerFactory.getLogger(CSVController.class);

    @GetMapping("/api/getCSVHeaders")
    public ResponseEntity<String> getCSVHeaders(@RequestParam("encoded_file_path")  String encodedFilePath){
        log.info("Start: getCSVHeaders method in CSVController");
        var result = "";
        HttpStatus httpStatus = null;
        try {
            if(Files.exists(Paths.get(encodedFilePath))) {
                List<String> csvHeaders=  new ArrayList<>(CsvFileReadUtil.readCSVHeaders(encodedFilePath));
                httpStatus = HttpStatus.OK;
                csvHeaders.removeAll(CSV_HEADERS_MAPPING.keySet());
                result = objectMapper().writeValueAsString(csvHeaders);
            } else {
                httpStatus = HttpStatus.NOT_FOUND;
            }
        }catch(Exception e) {
            log.error("Error Occurred while fetching the getCSVHeaders : ",e);
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        log.info("End: getCSVHeaders method in CSVController");
        return new ResponseEntity<>(result, httpStatus);
    }

    @GetMapping("/api/getCSV")
    public ResponseEntity<String> getCSV(@RequestParam("encoded_file_path")  String encodedFilePath,
                                         @RequestParam("meta_data_mapping")  String metaDataMapping){
        log.info("Start: getCSV method in CSVController");
        var result = "";
        HttpStatus httpStatus = null;
        try {
            if(Files.exists(Paths.get(encodedFilePath))) {
                ScheduledMigrationJobsVO vo = ScheduledMigrationJobsVO.builder().
                        csvLocationPath(encodedFilePath)
                        .jsonMetadataMapping(metaDataMapping)
                        .build();
                List<MigrationJobRequestItem> csvHeaders=  CsvFileReadUtil.csvFileReader(vo);
                httpStatus = HttpStatus.OK;
                result = objectMapper().writeValueAsString(csvHeaders);
            } else {
                httpStatus = HttpStatus.NOT_FOUND;
            }
        }catch(Exception e) {
            log.error("Error Occurred while fetching the getCSVHeaders : ",e);
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        log.info("End: getCSV method in CSVController");
        return new ResponseEntity<>(result, httpStatus);
    }
}
