package cn.acheng1314.device.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;


/**
 * app类型的返回包装信息
 *
 * @author cheng
 */
@Data
@ApiModel("app类型的返回包装信息")
public class AppTypeVO implements Serializable {

    @ApiModelProperty(value = "app类型id")
    private Integer id;

    @ApiModelProperty(value = "app名称")
    private String name;

    /**
     * app类型：1整包，2拆分包
     */
    @ApiModelProperty(value = "app包类型")
    private Integer type;

    @ApiModelProperty(value = "app包类型名称")
    private String typeName;

    @ApiModelProperty(value = "app对应的设备类型")
    private Integer deviceType;
    private String deviceTypeName;

    @ApiModelProperty(value = "app描述")
    private String remark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;


}
