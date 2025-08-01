package com.iqvia.cmp.importtool.response;

import com.iqvia.cmp.importtool.vo.MigrationJobDetailsVO;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class MigrationJobDetailsResponse extends BaseResponse {

	private Integer totalRecords;
	private List<MigrationJobDetailsVO> migrationDetailsList;
	
}
