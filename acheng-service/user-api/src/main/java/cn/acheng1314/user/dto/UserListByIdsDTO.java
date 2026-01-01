package cn.acheng1314.user.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@ApiModel(value = "根据id列表查询用户列表入参")
@Data
@AllArgsConstructor
public class UserListByIdsDTO implements Serializable {

    @NotEmpty(message = "请输入正确的ID列表")
    @ApiModelProperty(required = true, value = "id列表", example = "1,2,3,4,5")
    private List<Long> userIds;

    public UserListByIdsDTO() {
    }
}
