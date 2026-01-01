package cn.acheng1314.youdao.model;

import lombok.Builder;
import lombok.Getter;

import java.io.Serializable;

@Getter
@Builder
public class YouDaoOCRRequest implements Serializable {

    private final String appKey;

    private final String subscriptionKey;

    /**
     * 要识别的图片，需要Base64编码/必须是Base64编码
     */
    private final String img;

    /**
     * 地址
     */
    private final String host;

}
