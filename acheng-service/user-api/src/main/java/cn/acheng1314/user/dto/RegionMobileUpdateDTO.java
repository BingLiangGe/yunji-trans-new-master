package cn.acheng1314.user.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class RegionMobileUpdateDTO {

    @NotNull(message = "id不能为空")
    private Integer id;

    private String mobile;

    private Integer regionId;
}
