package cn.acheng1314.trans.dto;

import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 默认选择语种与目标语种选翻译渠道
 */
@Data
public class UpdateTransLangDefaultDTO implements Serializable {

    @ApiModelProperty(required = true, value = "编号主键", example = "1")
    private Long id;
    @ApiModelProperty(required = true, value = "源语言id", example = "122")
    private Long fromLangId;

    @ApiModelProperty(required = true, value = "源语言中文名", example = "中文")
    private String fromLangNameZh;

    @ApiModelProperty(required = true, value = "源语言code", example = "zh")
    private String fromLangCode;

    @ApiModelProperty(required = true, value = "目标语言id", example = "26")
    private Long toLangId;

    @ApiModelProperty(required = true, value = "目标中文名", example = "英语")
    private String toLangNameZh;

    @ApiModelProperty(required = true, value = "目标语言code", example = "en")
    private String toLangCode;

    @ApiModelProperty(required = false, value = "平均时间", example = "88")
    private Long avgTime;

    @ApiModelProperty(required = true, value = "平台id", example = "1")
    private Long tflag;

    @ApiModelProperty(required = false, value = "是否支持,1支持0不支持", example = "1")
    private Integer isSupport;

    @ApiModelProperty(required = true, value = "区域编码", example = "1")
    private String regionCode;

    @ApiModelProperty(required = false, value = "创建时间", example = "2020-03-11 22:53:23")
    private LocalDateTime createTime;

    @ApiModelProperty(required = false, value = "更改时间", example = "2020-03-11 22:53:25")
    private LocalDateTime updateTime;


}