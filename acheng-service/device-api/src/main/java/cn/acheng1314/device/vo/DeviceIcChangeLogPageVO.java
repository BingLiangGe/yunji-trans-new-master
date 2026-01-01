package cn.acheng1314.device.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DeviceIcChangeLogPageVO {

    /**
     * 用户姓名
     */
    private String username;

    /**
     * 用户手机号
     */
    private String phone;

    /**
     * ble地址
     */
    private String ble;

    /**
     * 旧ic地址
     */
    private String oldIc;

    /**
     * 新ic地址
     */
    private String newIc;

    /**
     * 操作人名称
     */
    private String creatorName;

    /**
     * 操作人账号
     */
    private String creatorAccount;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
