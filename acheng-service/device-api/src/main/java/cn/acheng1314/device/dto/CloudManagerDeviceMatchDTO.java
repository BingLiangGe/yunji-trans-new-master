package cn.acheng1314.device.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class CloudManagerDeviceMatchDTO implements Serializable {

    private String deviceTag;

    private String userId;

    private String userAccount;

    private String deviceName;

    //蓝牙耳机mac地址
    private String macBluetooth;

    //蓝牙耳机ble地址
    private String macBle;

    private String ble;

    private String ic;

    /**
     * ios识别设备专用字段
     */
    private String bt;

    //是否需要异步推送
    private boolean needPush;

}
