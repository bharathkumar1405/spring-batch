package com.iqvia.cmp.importtool.response;

import com.iqvia.cmp.importtool.vo.SourceConnectorTypesVO;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class SourceConnectorTypesResponse extends BaseResponse {

	private List<SourceConnectorTypesVO> sourceConnectorTypesList;
	
}
