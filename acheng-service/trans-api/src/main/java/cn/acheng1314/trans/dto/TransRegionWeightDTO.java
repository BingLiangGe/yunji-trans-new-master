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
 * 权重
 */
@Data
@ApiModel("权重设置")
public class TransRegionWeightDTO implements Serializable {
    @ApiModelProperty(required = false, value = "主键，创建时为空", example = "1")
    private Long id;
    @ApiModelProperty(required = true, value = "区域名称", example = "中国")
    @NotNull(message = "区域名称不能为空")
    private String regionName;

    @ApiModelProperty(required = true, value = "区域code", example = "cn")
    @NotNull(message = "区域code不能为空")
    private String regionCode;
    @ApiModelProperty(required = true, value = "翻译类型", example = "tt")
    @NotNull(message = "类型不能为空")
    private String transType;

    @ApiModelProperty(required = true, value = "渠道标识", example = "4")
    @NotNull(message = "渠道标识不能为空")
    private Long tflag;
    @ApiModelProperty(required = true, value = "权重值", example = "1")
    @NotNull(message = "权重值不能为空")
    private Integer weight;

    @ApiModelProperty(required = false, value = "创建时间", example = "2020-03-11 22:53:23")
    private LocalDateTime createTime;

    @ApiModelProperty(required = false, value = "更新时间", example = "2020-03-11 22:53:23")
    private LocalDateTime updateTime;

}
