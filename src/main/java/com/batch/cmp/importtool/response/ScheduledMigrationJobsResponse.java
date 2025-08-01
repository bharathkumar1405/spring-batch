package com.iqvia.cmp.importtool.response;

import com.iqvia.cmp.importtool.vo.MigrationJobDetailsVO;
import com.iqvia.cmp.importtool.vo.ScheduledMigrationJobsVO;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class ScheduledMigrationJobsResponse extends BaseResponse {

	private List<ScheduledMigrationJobsVO> scheduledMigrationJobs;
	
}
