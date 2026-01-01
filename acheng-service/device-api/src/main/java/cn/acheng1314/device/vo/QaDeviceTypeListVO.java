package cn.acheng1314.device.vo;

import lombok.Data;

import java.io.Serializable;

@Data
public class QaDeviceTypeListVO implements Serializable {

    /**
     * 设备类型id
     */
    private String id;

    /**
     * 设备类型名称
     */
    private String deviceTypeName;

    public static QaDeviceTypeListVO builder(String id, String deviceTypeName) {
        QaDeviceTypeListVO vo = new QaDeviceTypeListVO();
        vo.setId(id);
        vo.setDeviceTypeName(deviceTypeName);
        return vo;
    }

}
