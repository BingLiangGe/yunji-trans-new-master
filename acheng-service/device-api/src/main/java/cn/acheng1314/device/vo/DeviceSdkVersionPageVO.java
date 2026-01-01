package cn.acheng1314.device.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class DeviceSdkVersionPageVO implements Serializable {

    /**
     * 主键
     */
    private Integer id;

    /**
     * 版本号
     */
    private String version;

    /**
     * 渠道id
     */
    private Integer regionId;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 修改时间
     */
    private LocalDateTime updateTime;

}
