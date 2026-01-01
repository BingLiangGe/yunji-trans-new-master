package cn.acheng1314.sms.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 阿里短信参数
 */
@Data
public class AliSmsDTO implements Serializable {
    /**
     * 手机
     */
    private String mobile;
    /**
     * 签名
     */
    private String bodySign;
    /**
     * 模板号
     */
    private String template;
}
