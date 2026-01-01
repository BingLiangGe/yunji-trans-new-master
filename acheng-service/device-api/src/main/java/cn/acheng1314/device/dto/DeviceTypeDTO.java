package cn.acheng1314.device.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@ApiModel("设备类型创建、修改包装对象")
public class DeviceTypeDTO implements Serializable {


    private Integer id;

    @ApiModelProperty(required = true, value = "设备类型", example = "设备类型001")
    @NotNull(message = "设备类型名称不能为空！")
    private String name;

    @ApiModelProperty(required = true, value = "设备图片地址", example = "www.baidu.com")
    private String imgUrl;

    @ApiModelProperty(required = true, value = "类型code", example = "lanya")
    private String code;

    /**
     * 设别类型详细说明
     */
    @ApiModelProperty(required = true, value = "设备类型描述", example = "设备类型001是云集产品线下满的新产品。")
    @NotNull(message = "设备类型描述不能为空！")
    private String remark;

    /**
     * 加密状态
     */
    @ApiModelProperty(required = true, value = "是否需要加密", example = "true")
    @NotNull(message = "加密状态不能为空！")
    private Boolean isEncrypt;

    /**
     * 是否系统自动激活
     */
    @ApiModelProperty(value = "是否系统自动激活", example = "true")
    private Boolean isAutoActive;

    /**
     * 加密状态
     */
    @ApiModelProperty(required = true, value = "是否需要参与测试", example = "true")
    @NotNull(message = "是否需要参与测试状态不能为空")
    private Boolean isTest;

    /**
     * 是否需要解绑
     */
    private Boolean needUnbind;
}
