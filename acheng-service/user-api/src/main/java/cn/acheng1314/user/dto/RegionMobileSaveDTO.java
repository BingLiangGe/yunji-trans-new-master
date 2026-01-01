package cn.acheng1314.user.dto;


import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;


@Data
public class RegionMobileSaveDTO {

    //手机号
    @NotBlank(message = "手机号不能为空")
    private String mobile;

    //渠道code
    @NotNull(message = "渠道不能为空")
    private String regionCode;

}
