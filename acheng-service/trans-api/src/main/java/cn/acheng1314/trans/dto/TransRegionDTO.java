package cn.acheng1314.trans.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 区域
 */
@Data
@ApiModel("区域")
public class TransRegionDTO implements Serializable {

    /**
     * 区域主键
     */
    @ApiModelProperty(required = false, value = "区域id", example = "1")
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
