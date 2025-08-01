package com.iqvia.cmp.importtool.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MigrationJobRequest {
	private Integer migrationJobId;
	private Integer sourceConnectorId;
	private Integer destinationConnectorId;
	private String jobDescription;
	private Integer otcsObjectId;
	private String csvFileMigrationFlag;
	private String sourcePath;
	private String absolutePathInCsv;
	private String csvLocationPath;
	private String jsonMetadataMapping;
	private String scheduledDateTime;
	private String jobStatus;
	private boolean runOnDemand;
	private String modifiedBy;
}
