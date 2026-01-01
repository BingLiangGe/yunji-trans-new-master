package cn.acheng1314.trans.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class TransLangDefaultDTO implements Serializable {

    @ApiModelProperty(required = false, value = "默认语言,创建时为空", example = "1")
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

    @ApiModelProperty(required = true, value = "区域编码", example = "cn")
    private String regionCode;

    @ApiModelProperty(required = false, value = "创建时间", example = "2020-03-11 22:53:23")
    private LocalDateTime createTime;

    @ApiModelProperty(required = false, value = "更改时间", example = "2020-03-11 22:53:25")
    private LocalDateTime updateTime;


}