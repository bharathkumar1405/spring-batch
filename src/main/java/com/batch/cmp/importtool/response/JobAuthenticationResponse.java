package com.iqvia.cmp.importtool.response;

import com.iqvia.cmp.importtool.vo.MigrationJobAuthenticationVO;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class JobAuthenticationResponse extends BaseResponse {

	private MigrationJobAuthenticationVO migrationJobAuthentication;
}
