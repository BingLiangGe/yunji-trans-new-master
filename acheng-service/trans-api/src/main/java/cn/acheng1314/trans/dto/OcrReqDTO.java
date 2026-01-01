package cn.acheng1314.trans.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class OcrReqDTO implements Serializable {
    /**
     * 图片base64
     */
    private String img;
    /**
     * 语言id
     */
    private Long langId;
    /**
     * 语言code
     */
    private String langCode;
    /**
     * 访问的ip
     */
    private String ip;

    /**
     * 调用的设备号
     */
    private String deviceId;


}
