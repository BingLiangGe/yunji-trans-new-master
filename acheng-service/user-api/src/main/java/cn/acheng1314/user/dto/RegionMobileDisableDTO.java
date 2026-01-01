package cn.acheng1314.user.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class RegionMobileDisableDTO {

    @NotNull(message = "id不能为空")
    private Integer id;

    //禁用状态 0:false 1:true
    @NotNull(message = "请选择状态")
    private Integer disableStatus;
}
