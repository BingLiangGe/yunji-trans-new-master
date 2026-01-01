package cn.acheng1314.aliyun.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Title: OSS仓库名称
 * @Author: X-TAN
 * @Date: 2020/6/1 13:36
 */
@Getter
@AllArgsConstructor
public enum OSSBucketEnum {

    YJ_SPEECH("yunji-speech"),
    YJ_SPEECH_HK("yunji-speech-hk");

    private final String name;
}
