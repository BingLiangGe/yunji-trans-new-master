package cn.acheng1314.app.vo;

import cn.acheng1314.push.dto.SmsCodeDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Data
public class SmsCodeVO {

    @NotBlank(message = "手机号不能为空")
    private String userAccount;

    /**
     * 短信验证码类型//0默认1注册、2登录、3、修改密码、4、更换手机号 5 重置密码
     */
    @ApiModelProperty(value = "短信类型1注册、2登录、3、修改密码、4、更换手机号", required = true)
    private Integer smsType = 0;
    /**
     * 签名
     */
    @ApiModelProperty(value = "短信签名", required = true)
    @NotNull(message = "验证码签名不能为空", groups = {SmsCodeDTO.send.class})
    private Integer codeSign;


    @ApiModelProperty(value = "国家区号", required = true)
    @NotNull(message = "区号不能为空", groups = {SmsCodeDTO.send.class})
    private String countryCode;
}
