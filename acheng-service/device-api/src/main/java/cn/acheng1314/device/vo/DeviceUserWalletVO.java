package cn.acheng1314.device.vo;

import lombok.Data;

@Data
public class DeviceUserWalletVO {

    private String deviceTag; //设备唯一标识
    private Integer regionId; //渠道id
    private String region; //渠道
    private String userAccount; //用户账户
    private String wallet; //账户余额
    private String createTime; //账户创建时间
}
