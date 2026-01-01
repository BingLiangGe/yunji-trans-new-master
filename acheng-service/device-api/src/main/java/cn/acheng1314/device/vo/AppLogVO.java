package cn.acheng1314.device.vo;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
@ApiModel("app更新返回包装信息")
public class AppLogVO implements Serializable {

    private Long id;

    private String appName;

    private Integer appTypeId;
    private String appTypeName;

    private Integer regionId;
    private String regionName;

    private Boolean isBeta;

    private Integer appVersion;

    private String url;

    private Integer deviceType;
    private String deviceTypeName;

    /**
     * 是否为强制更新
     */
    private Boolean updateTag;

    private String appVersionName;

    private List<String> updateDevice;

    private String remark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;


}
