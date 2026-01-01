
package com.yunji.common.exception;


import org.springframework.http.HttpStatus;


import com.yunji.common.enums.ApiHttpStatus;

import lombok.Data;

@Data
public class BindApiException extends RuntimeException {

    /**
     *
     */
    private static final long serialVersionUID = -4137688758944857209L;

    /**
     * http状态码
     */
    private Integer httpStatusCode;


    /**
     * @param httpStatus http状态码
     */
    public BindApiException(ApiHttpStatus httpStatus) {
        super(httpStatus.getMsg());
        this.httpStatusCode = httpStatus.value();
    }

    /**
     * @param httpStatus http状态码
     */
    public BindApiException(ApiHttpStatus httpStatus, String msg) {
        super(msg);
        this.httpStatusCode = httpStatus.value();
    }

    public BindApiException(Integer code, String message) {
        super(message);
        this.httpStatusCode = code;
    }


    public BindApiException(String msg) {
        super(msg);
        this.httpStatusCode = HttpStatus.BAD_REQUEST.value();
    }


    public Integer getHttpStatusCode() {
        return httpStatusCode;
    }

}
