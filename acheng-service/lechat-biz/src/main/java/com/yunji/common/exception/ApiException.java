package com.yunji.common.exception;


import com.yunji.common.enums.ResultEnum;

import lombok.Data;

@Data
public class ApiException extends RuntimeException {

	public Integer code;
	public String msg;

	public ApiException(ResultEnum resultEnum) {

		super(resultEnum.getMessage());
		this.code = resultEnum.getCode();
		this.msg = resultEnum.getMessage();

	}

	public ApiException(Integer code, String message) {
		super(message);
		this.code = code;
		this.msg = message;
	}

}
