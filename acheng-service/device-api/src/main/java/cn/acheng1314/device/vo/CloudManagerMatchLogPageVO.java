package cn.acheng1314.device.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CloudManagerMatchLogPageVO {

    /**
     * 用户名
     */
    private String username;

    /**
     * 手机号
     */
    private String phone;

    /**
     * ble地址
     */
    private String ble;

    /**
     * ic地址
     */
    private String ic;

    /**
     * 设备类型名称
     */
    private String deviceTypeName;

    /**
     * 设备别名
     */
    private String deviceNickName;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

}
