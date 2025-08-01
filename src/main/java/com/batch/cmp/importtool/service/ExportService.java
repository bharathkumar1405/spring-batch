package com.iqvia.cmp.importtool.service;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.stereotype.Service;

import com.iqvia.cmp.importtool.vo.JobReconciliationRecordsVO;

@Service
public class ExportService {
	
	@SuppressWarnings("deprecation")
	public void writeToCsv(List<JobReconciliationRecordsVO> reconciliationRecords, PrintWriter writer) throws IOException {
		
		try (CSVPrinter csvPrinter = new CSVPrinter(writer, CSVFormat.DEFAULT.withHeader("Migration Job Id", "Migration Version Id", "File Path", "File Name", 
                				"File Name", "Document Title", "OTCS Version Id", "OTCS Object Id", "Category Id",
                				"Attribute Metadata Mapping", "Failure Reason"))) {
			for (JobReconciliationRecordsVO jobReconReport : reconciliationRecords) {
                csvPrinter.printRecord(
                		jobReconReport.getMigrationJobId(), jobReconReport.getMigrationVersionId(), jobReconReport.getFilePath(), 
                		jobReconReport.getFileName(), jobReconReport.getDocumentTitle(), jobReconReport.getOtcsVersionId(), jobReconReport.getOtcsObjectId(),
                		jobReconReport.getCategoryId(), jobReconReport.getAttributeMetadata(), jobReconReport.getFailureReason());
            }
			csvPrinter.flush();
		}
	}
}
