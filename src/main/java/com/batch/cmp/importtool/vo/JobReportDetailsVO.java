package com.iqvia.cmp.importtool.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDate;

@Data
public class JobReportDetailsVO {

	private Integer schedulerJobId;
	private Integer versionId;
	@JsonFormat (shape = JsonFormat.Shape.STRING, pattern = "MM/DD/YYYY")
	private LocalDate jobCreatedDate;
	@JsonFormat (shape = JsonFormat.Shape.STRING, pattern = "MM/DD/YYYY")
	private LocalDate scheduledDate;
	private Integer jobStatus;
	@JsonFormat (shape = JsonFormat.Shape.STRING, pattern = "MM/DD/YYYY")
	private LocalDate jobStartTime;
	@JsonFormat (shape = JsonFormat.Shape.STRING, pattern = "MM/DD/YYYY")
	private LocalDate jobEndTime;
	@JsonFormat (shape = JsonFormat.Shape.STRING, pattern = "MM/DD/YYYY")
	private LocalDate jobDuration;
	private Integer successCount;
	private Integer failCount;
}
