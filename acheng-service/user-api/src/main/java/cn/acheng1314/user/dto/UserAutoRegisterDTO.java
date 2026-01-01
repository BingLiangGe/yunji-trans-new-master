package cn.acheng1314.user.dto;

import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@ApiModel(value = "用户注册参数封装")
@Data
public class UserAutoRegisterDTO extends Model<UserAutoRegisterDTO> {

    @ApiModelProperty(required = true, value = "昵称", example = "小马哥")
    @NotNull(message = "昵称不能为空")
    private String nickName;

}
