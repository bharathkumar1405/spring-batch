package com.iqvia.cmp.importtool.response;

import com.iqvia.cmp.importtool.vo.DestinationConnectorTypesVO;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class DestinationConnectorTypesResponse extends BaseResponse {

	private List<DestinationConnectorTypesVO> destinationConnectorTypesList;
	
}
