package cn.acheng1314.operator.dto;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
public class GetSkydriveMealByTypeDTO implements Serializable {

    @NotEmpty(message = "网盘类型不能为空！")
    private String type;

    @NotNull(message = "区域id不能为空！")
    private Integer regionId;

}
