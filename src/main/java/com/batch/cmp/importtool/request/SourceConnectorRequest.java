package com.iqvia.cmp.importtool.request;

import lombok.Data;

@Data
public class SourceConnectorRequest {

	private Integer sourceConnectorId;
	private String sourceConnectorName;
	private Integer sourceConnectorTypeId;
	private String sourceBasePathUrl;
	private String sourceUserName;
	private String sourcePassword;
	private String modifiedBy;
}
