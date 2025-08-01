package com.iqvia.cmp.importtool.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MigrationJobStatusRequest {
	private Integer migrationJobId;
	private String jobDescription;
	private String executionDateTime;
	private String jobStatus;
	private String modifiedBy;
//	private String rerunDateTime;
//	private String rerunBy;
}
