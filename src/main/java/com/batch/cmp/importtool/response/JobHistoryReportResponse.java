package com.iqvia.cmp.importtool.response;

import com.iqvia.cmp.importtool.vo.JobHistoryReportVO;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class JobHistoryReportResponse extends BaseResponse {

	private Integer totalRecords;
	private List<JobHistoryReportVO> jobHistoryReportList;
	
}
