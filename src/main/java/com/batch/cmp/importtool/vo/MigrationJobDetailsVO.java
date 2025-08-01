package com.iqvia.cmp.importtool.vo;

import static com.iqvia.cmp.importtool.util.Constants.DB_DATE_PATTERN;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MigrationJobDetailsVO {
	private Integer migrationJobId;
	private Integer sourceConnectorId;
	private String sourceConnectorName;
	private Integer destConnectorId;
	private String destinationConnectorName;
	private String jobDescription;
	private String sourcePath;
	private String absolutePathInCsv;
	private String csvLocationPath;
	private String otcsObjectId;
	@JsonFormat (shape = JsonFormat.Shape.STRING, pattern = DB_DATE_PATTERN)
	private LocalDateTime scheduledDateTime;
	@JsonFormat (shape = JsonFormat.Shape.STRING, pattern = DB_DATE_PATTERN)
	private LocalDateTime executionDateTime;
	private String jobStatus;
	private String createdBy;
	@JsonFormat (shape = JsonFormat.Shape.STRING, pattern = DB_DATE_PATTERN)
	private LocalDateTime rerunDateTime;
	private String rerunBy;
	private boolean csvFileMigration;
	private String jsonMetadataMapping;
	private boolean skipDuplicates;
}
