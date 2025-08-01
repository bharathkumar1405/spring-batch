package com.iqvia.cmp.importtool.response;

import lombok.Data;

@Data
public class BaseResponse {

	private String status;
	private String errorCode;
	private String message;
}
