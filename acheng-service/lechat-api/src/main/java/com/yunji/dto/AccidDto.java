package com.yunji.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 加入的群
 */
@Data
@ApiModel("我加入的群")
public class AccidDto {
	@ApiModelProperty(required = true, value = "我的账号", example = "123a226")
	@NotBlank(message = "账号不能为空")
	private String accid;

	@ApiModelProperty(required = true, value = "每页大小", example = "20")
	private Integer pageSize = 20;
	@ApiModelProperty(required = true, value = "页码", example = "2")
	@NotNull(message = "页码不能空")
	private Integer pageNo = 1;
}
