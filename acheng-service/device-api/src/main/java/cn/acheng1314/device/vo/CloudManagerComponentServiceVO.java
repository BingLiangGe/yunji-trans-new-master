package cn.acheng1314.device.vo;

import lombok.Data;

@Data
public class CloudManagerComponentServiceVO {

    private Integer regionId;       //渠道id
    private String region;      //渠道名
    private Integer deviceTypeId;   //设备型号id
    private String deviceType;      //设备型号名

    private Integer serviceId;      //设备服务id
    private String serviceName;     //设备服务名
    private Integer abilityId;      //设备能力id
    private String abilityName;     //设备能力名
}
