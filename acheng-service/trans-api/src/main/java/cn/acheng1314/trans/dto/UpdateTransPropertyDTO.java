package cn.acheng1314.trans.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 翻译配置属性
 */
@Data
@ApiModel("翻译配置属性修改")
public class UpdateTransPropertyDTO implements Serializable {

    @ApiModelProperty(required = true, value = "翻译配置属性id,修改时不能为空", example = "1")
    @NotNull(message = "修改时id不能为空")
    private Long id;

    /**
     * api接口host
     */
    @ApiModelProperty(required = true, value = "平台接口host", example = "http://tts.baidu.com/api")
    private String host;

    /**
     * 鉴权接口host
     */
    @ApiModelProperty(required = true, value = "平台鉴权url", example = "http://esion.microsoft.com/auth/api")
    private String authHost;

    /**
     * tts host
     */
    @ApiModelProperty(required = true, value = "tts host", example = "http://alefent.com/tts")
    private String ttsHost;

    /**
     * appId
     */
    @ApiModelProperty(required = true, value = "APPID", example = "ab132ds")
    private String appId;

    /**
     * clientId
     */
    @ApiModelProperty(required = true, value = "clientId", example = "abca132acdds12")
    private String clientId;

    /**
     * 区域编码
     */
    @ApiModelProperty(required = true, value = "区域", example = "easion")
    private String region;

    /**
     * asr tts subscriptionKey
     */
    @ApiModelProperty(required = true, value = "asr tts 密钥key", example = "abc131334421addsad")
    private String speechSubScriptionKey;

    /**
     * subscriptionKey
     */
    @ApiModelProperty(required = true, value = "文本翻译 密钥key", example = "agbdadsded12")
    private String subScriptionKey;

    /**
     * appkey
     */
    @ApiModelProperty(required = true, value = "app key", example = "adbacc1231f")
    private String appkey;

    /**
     * 用户名
     */
    @ApiModelProperty(required = true, value = "用户名", example = "user13")
    private String userName;

    /**
     * 密码
     */
    @ApiModelProperty(required = true, value = "密码", example = "mypassword123")
    private String password;

    /**
     * 翻译通道
     */
    @ApiModelProperty(required = true, value = "翻译渠道", example = "4")
    private Long channelId;

    @ApiModelProperty(required = false, value = "创建时间", example = "2020-03-11 22:53:23")
    private LocalDateTime createTime;

    @ApiModelProperty(required = false, value = "更改时间", example = "2020-03-11 22:53:25")
    private LocalDateTime updateTime;


}