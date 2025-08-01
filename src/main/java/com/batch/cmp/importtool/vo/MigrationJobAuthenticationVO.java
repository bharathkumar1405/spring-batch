package com.iqvia.cmp.importtool.vo;

import lombok.Data;

@Data
public class MigrationJobAuthenticationVO {

	private String sourceConnectorName;
	private String sourceConnectorType;
	private String sourceBasePath;
	private String sourceUserName;
	private String sourcePassword;
	private String destinationConnectorName;
	private String destinationConnectorType;
	private String destinationBasePath;
	private String destinationUserName;
	private String destinationPassword;
}
