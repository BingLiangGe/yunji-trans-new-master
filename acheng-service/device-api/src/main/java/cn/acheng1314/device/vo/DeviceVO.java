package cn.acheng1314.device.vo;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@ApiModel("入库设备查询结果包装信息")
public class DeviceVO implements Serializable {

    private Long id;

    /**
     * 设备唯一标识符
     */
    private String tag;

    /**
     * 设备型号id
     */
    private Integer deviceTypeId;

    private String deviceTypeName;

    /**
     * 设备销售渠道ID
     */
    private Integer regionId;

    private String regionName;


    /**
     * 设备批号
     */
    private String lotCode;

    /**
     * 设备激活状态
     */
    private Boolean activeStatus;

    /**
     * 设备入库时间
     */
    private LocalDateTime loginDate;


    /**
     * 设备说明
     */
    private String remark;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
