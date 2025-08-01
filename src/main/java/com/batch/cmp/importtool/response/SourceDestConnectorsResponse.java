package com.iqvia.cmp.importtool.response;

import java.util.List;

import com.iqvia.cmp.importtool.vo.DestinationConnectorNamesVO;
import com.iqvia.cmp.importtool.vo.SourceConnectorNamesVO;

import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class SourceDestConnectorsResponse extends BaseResponse {

	private List<SourceConnectorNamesVO> sourceConnectors;
	private List<DestinationConnectorNamesVO> destinationConnectors;
}
