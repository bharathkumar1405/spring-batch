package com.iqvia.cmp.importtool.response;

import com.iqvia.cmp.importtool.vo.SourceConnectorVO;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class SourceConnectorResponse extends BaseResponse {

	private Integer totalRecords;
	private List<SourceConnectorVO> SourceConnectorsList;
}
