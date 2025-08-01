package com.iqvia.cmp.importtool.response;

import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class CreateMigrationJobResponse extends BaseResponse {

	private Integer migrationJobId;
	
}
