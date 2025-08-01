package com.iqvia.cmp.importtool.request;

import com.iqvia.cmp.importtool.vo.JobReportDetailsVO;
import lombok.Data;

import java.util.List;

@Data
public class JobReportRequest {

	private List<JobReportDetailsVO> jobRportDetailsVOList;
}
