package cn.acheng1314.device.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class QaDeviceTypePageVO implements Serializable {

    /**
     * 设备类型id
     */
    private String id;

    /**
     * 、
     * 设备类型名称
     */
    private String deviceTypeName;

    /**
     * 该设备类型中包含多少个设备
     */
    private Integer count;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 修改时间
     */
    private LocalDateTime updateTime;

}
