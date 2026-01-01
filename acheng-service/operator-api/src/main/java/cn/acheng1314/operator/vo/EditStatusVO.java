package cn.acheng1314.operator.vo;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 启动或禁用状态
 */
@Data
public class EditStatusVO implements Serializable {

    @NotNull(message = "活动id不能为空！")
    private Long activityId;

    @NotNull(message = "状态不能为空！")
    private Boolean status;

}
