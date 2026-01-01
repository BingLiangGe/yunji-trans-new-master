package cn.acheng1314.device.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class CloudManagerMatchLogAddDTO {

    /**
     * ble地址
     */
    @NotBlank(message = "ble不能为空")
    private String ble;

    /**
     * ic信息
     */
    @NotBlank(message = "ic不能为空")
    private String ic;

    /**
     * 用户名
     */
    @NotBlank(message = "用户名不能为空")
    private String username;

    /**
     * 手机号
     */
    @NotBlank(message = "手机号不能为空")
    private String phone;

    /**
     * 用户id
     */
    @NotBlank(message = "用户id不能为空")
    private String userId;

    /**
     * 设备别名
     */
    private String deviceNickName;

    /**
     * 设备型号
     */
    @NotBlank(message = "型号名不能为空")
    private String deviceTypeName;
}
