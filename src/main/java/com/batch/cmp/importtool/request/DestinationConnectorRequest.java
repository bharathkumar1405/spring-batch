package com.iqvia.cmp.importtool.request;

import lombok.Data;

@Data
public class DestinationConnectorRequest {

	private Integer destConnectorId;
	private String destConnectorName;
	private Integer destConnectorTypeId;
	private String destBasePathUrl;
	private String destUserName;
	private String destPassword;
	private String modifiedBy;
}
