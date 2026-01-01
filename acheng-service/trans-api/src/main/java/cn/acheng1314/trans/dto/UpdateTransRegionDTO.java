package cn.acheng1314.trans.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 区域
 */
@Data
@ApiModel("区域")
public class UpdateTransRegionDTO implements Serializable {

    /**
     * 区域主键
     */
    @ApiModelProperty(required = true, value = "区域id", example = "1")
    @NotNull(message = "修改id不能为空")
    private Long id;
    /**
     * 区域名称
     */
    @ApiModelProperty(required = true, value = "区域名称", example = "中国")
    @NotNull(message = "区域名称不能为空")
    private String regionName;
    /**
     * 区域编码
     */
    @ApiModelProperty(required = true, value = "区域code", example = "cn")
    @NotNull(message = "区域code不能为空")
    private String regionCode;

    @ApiModelProperty(required = false, value = "语种入库时间", example = "2020-03-11 22:53:23")
    private LocalDateTime createTime;

    @ApiModelProperty(required = false, value = "更改时间", example = "2020-03-11 22:53:25")
    private LocalDateTime updateTime;
}
