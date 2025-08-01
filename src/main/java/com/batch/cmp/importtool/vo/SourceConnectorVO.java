package com.iqvia.cmp.importtool.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SourceConnectorVO {

	private Integer sourceConnectorId;
	private String sourceConnectorName;
	private Integer sourceConnectorTypeId;
	private String sourceConnectorType;
	private String sourceBasePathUrl;
	private String sourceUserName;
	private String sourcePassword;
	@JsonFormat (shape = JsonFormat.Shape.STRING, pattern = "MM/dd/yyyy HH:mm:ss a")
	private LocalDateTime createdDate;
	@JsonFormat (shape = JsonFormat.Shape.STRING, pattern = "MM/dd/yyyy HH:mm:ss a")
	private LocalDateTime modifiedDate;
}
