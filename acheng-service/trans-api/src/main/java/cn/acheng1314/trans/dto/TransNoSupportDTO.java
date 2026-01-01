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

@Data
@ApiModel("不支持列表")
public class TransNoSupportDTO implements Serializable {
    @ApiModelProperty(required = false, value = "主键,", example = "1")
    private Long id;

    @ApiModelProperty(required = true, value = "翻译通道", example = "4")
    @NotNull(message = "平台翻译通道不能为空")
    private Long tflag;

    @ApiModelProperty(required = true, value = "通道名称", example = "google")
    @NotNull(message = "翻译通道名称不能为空")
    private String tflagName;

    @ApiModelProperty(required = true, value = "区域code", example = "cn")
    @NotNull(message = "区域code不能为空")
    private String areaCode;
    @ApiModelProperty(required = true, value = "翻译类型", example = "tts")
    @NotNull(message = "翻译类型不能为空")
    private String actionType;

    @ApiModelProperty(required = true, value = "是否支持1支持0为非支持", example = "0")
    @NotNull(message = "是否支持不能为空")
    private Integer isSupport;

    @ApiModelProperty(required = false, value = "创建时间", example = "2020-03-11 22:53:23")
    private LocalDateTime createTime;

    @ApiModelProperty(required = false, value = "更改时间", example = "2020-03-11 22:53:25")
    private LocalDateTime updateTime;


}