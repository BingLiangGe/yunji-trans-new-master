package com.yunji.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import lombok.Data;

@Data
public class SearchDto {

    @NotBlank(message = "搜索不能为空")
    private String searchName;

    private String accid;

    private Integer pageSize = 20;
    //	@NotNull(message="页码不能空")
    private Integer pageNo = 1;
}
