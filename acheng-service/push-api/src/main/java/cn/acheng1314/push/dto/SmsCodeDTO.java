package cn.acheng1314.push.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 验证码手机号
 */
@Data
public class SmsCodeDTO implements Serializable {

    /**
     * 手机号
     */
    @ApiModelProperty(value = "手机号", required = true)
//    @Pattern(regexp = RegexUtils.REGEX_MOBILE_EXACT, message = "手机号码格式错误")
    @NotBlank(message = "手机号码不能为空", groups = {send.class, get.class})
    @Size(min = 6, max = 18, message = "手机号长度6~18位")
    private String phone;

    /**
     * 短信验证码类型//0默认1注册、2登录、3、修改密码、4、更换手机号 5 重置密码
     */
    @ApiModelProperty(value = "短信类型1注册、2登录、3、修改密码、4、更换手机号", required = true)
    private Integer smsType = 0;
    /**
     * 签名
     */
    @ApiModelProperty(value = "短信签名", required = true)
    @NotNull(message = "验证码签名不能为空", groups = {send.class})
    private Integer codeSign;


    @ApiModelProperty(value = "国家区号", required = true)
    @NotNull(message = "区号不能为空", groups = {send.class})
    private String countryCode;

    public interface send {
    }

    public interface get {
    }

}
