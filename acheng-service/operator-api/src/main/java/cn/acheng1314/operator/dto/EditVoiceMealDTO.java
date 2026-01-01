package cn.acheng1314.operator.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

@ApiModel("修改语音包套餐包装类")
@Data
public class EditVoiceMealDTO implements Serializable {

    /**
     * id
     */
    @ApiModelProperty(required = true, value = "id", example = "1")
    @NotNull(message = "唯一标识不能为空！")
    private Long id;

    /**
     * 状态（true：可用，false：禁用）
     */
    @ApiModelProperty(required = true, value = "状态（true：可用，false：禁用）", example = "true")
    @NotNull(message = "状态不存在！请检查！")
    private Boolean status;

}
