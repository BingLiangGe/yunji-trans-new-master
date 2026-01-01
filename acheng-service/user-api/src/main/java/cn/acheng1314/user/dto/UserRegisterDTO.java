package cn.acheng1314.user.dto;

import acheng1314.cn.util.RegexUtils;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import java.time.LocalDateTime;

@ApiModel(value = "用户注册参数封装")
@Data
public class UserRegisterDTO extends Model<UserRegisterDTO> {

    @ApiModelProperty(required = true, value = "昵称", example = "小马哥")
    @NotNull(message = "昵称不能为空")
    private String nickName;

    @ApiModelProperty(required = true, value = "密码", example = "123456")
    @NotNull(message = "密码不能为空")
    private String password;

    @ApiModelProperty(required = true, value = "性别", example = "1")
    @NotNull(message = "性别不能为空")
    private Integer sex;

    @ApiModelProperty(required = true, value = "手机号", example = "10086")
    @NotNull(message = "手机号不能为空")
    @Pattern(regexp = RegexUtils.REGEX_MOBILE_EXACT,message = "不正确的手机号")
    private String mobile;

    @ApiModelProperty(required = true, value = "渠道ID", example = "8")
    @NotNull(message = "渠道ID不能为空")
    private Long regionId;

    private Boolean isCompany;

    @ApiModelProperty(required = true, value = "手机验证码", example = "678786")
    @NotNull(message = "验证码不能为空")
    private String smsCode;

}
