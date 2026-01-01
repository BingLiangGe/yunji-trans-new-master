package cn.acheng1314.trans.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.stereotype.Service;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@ApiModel("语种分页查询")
public class LangPageDTO implements Serializable {

    @ApiModelProperty(required = true, value = "每页条数", example = "15")
    @NotNull(message = "列表查询必须有每页条数！")
    private Long pageSize;

    @ApiModelProperty(required = true, value = "页码", example = "1")
    @NotNull(message = "列表查询必须有页码！")
    private Long pageNum;

    /**
     * 语种中文名称
     */
    private String langNameZh;

    /**
     * 设备入库时间
     */
    @ApiModelProperty(required = false, value = "创建时间", example = "2020-03-11 22:53:23")
    private LocalDateTime createTime;

    /**
     * 设备入库时间
     */
    @ApiModelProperty(required = false, value = "更新时间", example = "2020-03-11 22:53:23")
    private LocalDateTime updateTime;
}
