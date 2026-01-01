package cn.acheng1314.device.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class DeviceSystemInfoAddDTO {

    @NotBlank
    private String deviceTag;   //设备号

    private String sn;  //sn号

    private String mac;     //mac地址

    private String os;  //固件版本

    private String deviceName;  //设备名称

    private String battery;  //设备电量

    private String linkMode;  //连接方式
}
