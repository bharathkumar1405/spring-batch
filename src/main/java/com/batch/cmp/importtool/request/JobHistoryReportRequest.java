package com.iqvia.cmp.importtool.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobHistoryReportRequest {

	private Integer migrationJobId;
	private String jobDescription;
	private String scheduledDate;
	private String jobStatus;
	private String jobStartTime;
	private String jobEndTime;
	private String jobDuration;
	private Integer totalCount;
	private Integer successCount;
	private Integer failCount;
	private Integer duplicateCount;
	
}
