package com.yunji.common.vo;

import com.yunji.common.enums.ResultEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/*
 * http请求返回结果
 * */
@Data
public class ResultVO<T> {
    @ApiModelProperty(value = "返回状态码；200：成功")
    private Integer code;
    @ApiModelProperty(value = "描述信息")
    private String msg;
    @ApiModelProperty(value = "返回具体信息")
    private T result;
    @ApiModelProperty(value = "用户登录token，用户请求接口需传递")
    private String token;

    public ResultVO() {
    }

    public ResultVO(ResultEnum resultEnum) {
        this.code = resultEnum.getCode();
        this.msg = resultEnum.getMessage();
    }

}
