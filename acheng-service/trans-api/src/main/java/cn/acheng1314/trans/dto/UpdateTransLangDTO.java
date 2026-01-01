package cn.acheng1314.trans.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class UpdateTransLangDTO implements Serializable {

    @ApiModelProperty(required = true, value = "语种id", example = "1")
    @NotNull(message = "修改的id不能为空")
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