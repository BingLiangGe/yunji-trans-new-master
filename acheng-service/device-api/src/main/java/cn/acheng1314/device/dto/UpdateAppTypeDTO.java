package cn.acheng1314.device.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * app类型更新操作包装信息
 *
 * @author cheng
 */
@ApiModel("app类型更新操作包装信息")
@Data
public class UpdateAppTypeDTO implements Serializable {

    @NotNull(message = "更新app类型必须有id")
    private Integer id;

    @NotNull(message = "更新app类型必须有app名称")
    private String name;

    /**
     * app类型：1整包，2拆分包
     */
    @NotNull(message = "请选择app的安装包类型")
    private Integer type;

    @NotNull(message = "请确定app绑定的设备类型")
    private Integer deviceType;

    private String remark;
}
