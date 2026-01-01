package cn.acheng1314.alefen.model;

import lombok.Builder;
import lombok.Getter;

import java.io.Serializable;

@Getter
@Builder
public class AleFenASRRequest implements Serializable {

    private final String accessToken;

    /**
     * 该文本的语言
     */
    private final String languageCode;

    /**
     * 地址
     */
    private final String host;

}
