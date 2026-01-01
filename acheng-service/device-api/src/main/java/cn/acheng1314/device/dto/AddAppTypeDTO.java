package cn.acheng1314.device.dto;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@ApiModel("添加app类型包装信息")
public class AddAppTypeDTO implements Serializable {

    @NotNull(message = "app名称必须存在！")
    private String name;

    /**
     * app类型：1整包，2拆分包
     */
    @NotNull(message = "app类型必须存在！")
    private Integer type;

    @NotNull(message = "必须存在对应设备类型")
    private Integer deviceType;

    private String remark;

}
