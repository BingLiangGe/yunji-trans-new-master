package cn.acheng1314.device.dto;

import lombok.Data;

@Data
public class DeviceSystemInfoUpdateDTO {

    private String deviceTag;

    private String os; //固件版本

    private String deviceName;  //设备名称

    private String battery;  //设备电量

    private String linkMode;  //连接方式
}
