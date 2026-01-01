package cn.acheng1314.system.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;

@ApiModel(value = "系统用户分页查询包装")
@Data
public class AdminUserPageDTO implements Serializable {

    @ApiModelProperty(required = true, value = "每页条数", example = "15")
    @NotNull(message = "列表查询必须有每页条数！")
    private Long pageSize;

    @ApiModelProperty(required = true, value = "页码", example = "1")
    @NotNull(message = "列表查询必须有页码！")
    private Long pageNum;

    @ApiModelProperty(required = false, value = "登录用户名", example = "pc859107393")
    private String username;

    @ApiModelProperty(required = false, value = "昵称", example = "管理员001")
    private String nickname;

    @ApiModelProperty(required = false, value = "创建时间开始", example = "2020-5-18 11:43:34")
    private LocalDateTime createTimeStart;

    @ApiModelProperty(required = false, value = "创建时间结束", example = "2020-5-18 11:43:37")
    private LocalDateTime createTimeEnd;

}
