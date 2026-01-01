package cn.acheng1314.user.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;

@ApiModel(value = "用户列表查询信息包装")
@Data
public class UserListDTO implements Serializable {

    @NotNull(message = "请输入正确的每页条数")
    @ApiModelProperty(required = true, value = "每页条数", example = "15")
    private Long pageSize;

    @NotNull(message = "请输入正确的页码")
    @ApiModelProperty(required = true, value = "当前页码", example = "1")
    private Long pageNum;

    @ApiModelProperty(required = false, value = "手机号", example = "10086")
    private String mobile;

    @ApiModelProperty(required = false, value = "昵称", example = "张全蛋")
    private String nickName;

    @ApiModelProperty(required = false, value = "性别", example = "1")
    private Integer sex;

    @ApiModelProperty(required = false, value = "创建时间(开始)", example = "")
    private LocalDateTime createTimeStart;

    @ApiModelProperty(required = false, value = "创建时间(结束)", example = "")
    private LocalDateTime createTimeEnd;

}
