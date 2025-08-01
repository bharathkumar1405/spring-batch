package com.iqvia.cmp.importtool.response;

import java.util.List;

import com.iqvia.cmp.importtool.vo.JobReconciliationRecordsVO;

import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class JobReconciliationReportResponse extends BaseResponse {

	private List<JobReconciliationRecordsVO> jobReconciliationRecordsList;
	
}
