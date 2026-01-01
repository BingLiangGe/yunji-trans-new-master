package cn.acheng1314.trans.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class VipConfigTemporaryVO {

    private Integer id;

    private String regionId;

    private String regionName;

    private String deviceTypeIds;

    private String deviceTypeName;

    private LocalDateTime createTime;

    private Integer status;
}
