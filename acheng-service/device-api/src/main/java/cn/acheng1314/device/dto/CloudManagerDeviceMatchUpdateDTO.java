package cn.acheng1314.device.dto;

import lombok.Data;

@Data
public class CloudManagerDeviceMatchUpdateDTO {

    private String oldUserAccount;

    private String newUserAccount;

    private Integer deviceId;

    private String deviceName;

    private String deviceTag;
}
