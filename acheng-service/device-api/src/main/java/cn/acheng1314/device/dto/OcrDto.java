package cn.acheng1314.device.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * ocr数据包装
 */
@Data
public class OcrDto implements Serializable {

    //base64编码
    private String img;
    private Integer langId;
    private String langCode;
    //版本标识
    private String version;
}
