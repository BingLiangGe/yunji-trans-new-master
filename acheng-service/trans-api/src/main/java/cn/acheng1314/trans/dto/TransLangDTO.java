package cn.acheng1314.trans.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class TransLangDTO implements Serializable {

    @ApiModelProperty(required = false, value = "语种id,创建时为空", example = "1")
    private Long id;

    @ApiModelProperty(required = true, value = "语种中文名称", example = "中国汉语")
    private String langNameZh;

    @ApiModelProperty(required = false, value = "语种英文简称", example = "zh")
    private String langNameEn;

    @ApiModelProperty(required = false, value = "语种入库时间", example = "2020-03-11 22:53:23")
    private LocalDateTime createTime;

    @ApiModelProperty(required = false, value = "更改时间", example = "2020-03-11 22:53:25")
    private LocalDateTime updateTime;


}