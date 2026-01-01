package cn.acheng1314.device.vo;

import lombok.Data;

@Data
public class DeviceSystemInfoQueryVO {

    private String deviceTag; //设备号

    private String deviceTypeName; //设备类型名称

    private String sn; //sn号

    private String mac; //mac地址

    private String os; //固件版本

    private Integer deviceTypeId;  //设备类型Id

    private String deviceName;  //设备名称

    private String battery;  //设备电量

    private String linkMode;  //连接方式

}
