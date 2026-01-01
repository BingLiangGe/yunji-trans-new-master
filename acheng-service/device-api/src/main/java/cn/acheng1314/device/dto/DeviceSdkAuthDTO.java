package cn.acheng1314.device.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

@Data
public class DeviceSdkAuthDTO implements Serializable {

    @NotBlank(message = "sign不能为空！")
    private String sign;

    /**
     * 设备编号
     */
    @NotBlank(message = "imei不能为空！")
    private String imei;

    /**
     * sdk版本号
     */
    @NotBlank(message = "version不能为空！")
    private String vs;

    /**
     * sdk类型 @see {@link acheng1314.cn.constants.AuthSignTypeEnum}
     */
    @NotBlank(message = "sdkType不能为空！")
    private String sdkType;


    /**
     * aes加密后的APPID
     */
    private String appId;

}
