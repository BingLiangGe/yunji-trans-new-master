package com.yunji.common.vo;

import com.yunji.common.enums.ResultEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/*
 * http请求返回结果
 * */
@Data
public class Result<T> {

    @ApiModelProperty(value = "返回具体信息")
    private T result;
    @ApiModelProperty(value = "用户登录token，用户请求接口需传递")
    private String token;

    public Result() {
    }

}
