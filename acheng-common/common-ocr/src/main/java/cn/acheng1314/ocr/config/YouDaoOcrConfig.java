package cn.acheng1314.ocr.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.io.Serializable;

/**
 * 有道ocr配置
 *
 * @author cheng
 */
@Data
@Configuration
@ConfigurationProperties("youdao.ocr")
public class YouDaoOcrConfig implements Serializable {

    @Value(value = "http://openapi.youdao.com/ocrapi")
    private String url;


    @Value(value = "2287e609cbca8b0a")
    private String appKey;

    @Value(value = "ZmBPtM529Juhb9bPxkok6U82vkK5OGXH")
    private String appSecretkey;


}
