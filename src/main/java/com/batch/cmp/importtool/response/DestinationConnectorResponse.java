package com.iqvia.cmp.importtool.response;

import com.iqvia.cmp.importtool.vo.DestinationConnectorVO;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class DestinationConnectorResponse extends BaseResponse {

	private Integer totalRecords;
	private List<DestinationConnectorVO> destinationConnectorsList;
}
