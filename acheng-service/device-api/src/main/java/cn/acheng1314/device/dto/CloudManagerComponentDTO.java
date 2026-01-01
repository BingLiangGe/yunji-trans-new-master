package cn.acheng1314.device.dto;

import lombok.Data;

@Data
public class CloudManagerComponentDTO {

    private Long id;
    private Integer deviceTypeId;
    private Integer regionId;
    private String deviceAbility; //设备能力ids
    private String deviceService; //设备服务ids


}
