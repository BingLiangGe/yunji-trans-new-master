package cn.acheng1314.device.vo;

import lombok.Data;

@Data
public class DeviceActivityVO {

    private String tag; //设备唯一标识
    private Integer deviceTypeId; //设备类型id
    private String deviceTypeName; //设备类型
    private Integer regionId; //渠道id
    private String regionName; //渠道
    private String vipLevel; //会员等级
    private String startTime; //有效期开始时间
    private String endTime; //有效期结束时间
    private String lotCode; //批号
    private String activeTime; //激活时间
    private String mobile; //当前使用账号
    private Boolean canUse;//是否可用
}
