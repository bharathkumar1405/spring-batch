package com.iqvia.cmp.importtool.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class JobHistoryReportVO {

	private Integer jobHistoryReportId;
	private Integer migrationJobId;
	private String jobDescription;
	private String sourceConnectorName;
	private String destinationConnectorName;
	private String jobStatus;
	@JsonFormat (shape = JsonFormat.Shape.STRING, pattern = "MM/dd/yyyy HH:mm:ss a")
	private LocalDateTime jobStartTime;
	@JsonFormat (shape = JsonFormat.Shape.STRING, pattern = "MM/dd/yyyy HH:mm:ss a")
	private LocalDateTime jobEndTime;
	private String jobDuration;
	private Integer totalCount;
	private Integer successCount;
	private Integer failCount;
	private Integer duplicateCount;
	@JsonFormat (shape = JsonFormat.Shape.STRING, pattern = "MM/dd/yyyy HH:mm:ss a")
	private LocalDateTime createdDate;
}
