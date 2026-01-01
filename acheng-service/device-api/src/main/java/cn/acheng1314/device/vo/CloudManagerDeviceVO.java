package cn.acheng1314.device.vo;

import lombok.Data;

@Data
public class CloudManagerDeviceVO {

    private Long id;

    private String typeName;

    private Boolean onlineStatus;

    private String deviceTag;

    private String deviceImg;

    private Boolean defaultStatus;

    private String deviceTypeCode;

    //蓝牙地址
    private String macBluetooth;

    //蓝牙ble地址
    private String macBle;

    //ios识别设备专用字段
    private String bt;

    //ic号
    private String ic;

    private Integer regionId;
}
