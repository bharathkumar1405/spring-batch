package com.iqvia.cmp.importtool.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;import com.iqvia.cmp.importtool.dto.JsonMetadataMappingDTO;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScheduledMigrationJobsVO implements Serializable {

	private static final long serialVersionUID = 1L;
	private Integer migrationJobId;
	private Integer migrationVersionId;
	private String jobDescription;
	private String sourceConnectorName;
	private String destConnectorName;
	private String otcsObjectId;
	private String csvFileMigration;
	private String sourcePath;
	private String absolutePathInCsv;
	private String csvLocationPath;
	private String jsonMetadataMapping;
	private boolean skipDuplicates;
	}
