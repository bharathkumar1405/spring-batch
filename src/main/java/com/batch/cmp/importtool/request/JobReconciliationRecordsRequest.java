package com.iqvia.cmp.importtool.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobReconciliationRecordsRequest {
	
	private Integer migrationJobId;
	private Integer migrationVersionId;
	private String filePath;
	private String fileName;
	private String documentTitle;
	private Integer otcsVersionId;
	private Integer otcsObjectId;
	private Integer categoryId;
	private String attributeMetadata;
	private String failureReason;
}
