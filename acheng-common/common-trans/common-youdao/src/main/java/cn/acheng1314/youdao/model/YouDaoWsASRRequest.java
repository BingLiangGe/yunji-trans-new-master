package cn.acheng1314.youdao.model;

import cn.acheng1314.youdao.utils.SHA256Util;
import lombok.Builder;
import lombok.Getter;

import java.io.Serializable;

/**
 * 有道ws模式ASR请求参数实体
 */
@Getter
@Builder
public class YouDaoWsASRRequest implements Serializable {

    /**
     * 请求Id （唯一）
     */
    private final String requestId;

    /**
     * 有道应用Id
     */
    private final String appKey;

    /**
     * 请求Id
     */
    private final String salt;

    /**
     * 源语种code
     */
    private final String sourceLanguageCode;

    /**
     * 目标语种code
     */
    private final String targetLanguageCode;

    /**
     * 支持的翻译模式：
     * 实时语音识别（stream）
     * 整句翻译(sentence)
     */
    private final TransPattern transPattern;

    /**
     * 访问地址
     */
    private final String host;

    /**
     * 音频
     */
    private final byte[] voice;


    /**
     * 获取签名
     *
     * @param currentTime
     * @param appSecret
     * @return
     */
    public String getSign(long currentTime, String appSecret) {
        return SHA256Util.getDigestSHA256(this.appKey.concat(this.salt).concat(currentTime + "").concat(appSecret));
    }


    /**
     * 支持的翻译模式
     */
    public enum TransPattern {

        /**
         * 实时语音识别
         */
        STREAM {
            @Override
            public String toString() {
                return super.toString().toLowerCase();
            }
        },

        /**
         * 整句翻译
         */
        SENTENCE {
            @Override
            public String toString() {
                return super.toString().toLowerCase();
            }
        }

    }

}
