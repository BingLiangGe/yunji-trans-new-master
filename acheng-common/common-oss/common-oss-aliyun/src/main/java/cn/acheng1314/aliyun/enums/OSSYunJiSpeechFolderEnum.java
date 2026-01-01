package cn.acheng1314.aliyun.enums;


import acheng1314.cn.exceptions.BusinessException;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.stream.Stream;

/**
 * @Title: OSS仓库 = yunji-speech，该类为该仓库中的文件夹名称枚举
 * @Author: X-TAN
 * @Date: 2020/6/1 16:28
 */
@Getter
@AllArgsConstructor
public enum OSSYunJiSpeechFolderEnum {

    IMAGE(1, "image/"),

    VIDEO(2, "video/"),

    VOICE(3, "voice/"),

    APK(4, "apk/"),

    VOICE_ASR(5, "voice/asr/"),

    VOICE_TTS(6, "voice/tts_url/"),

    ASYNC_TRANSFER_VOICE(7, "voice/async/"),

    ASYNC_TRANSFER_TEXT(8, "text/async/"),

    COMMON_WORDS(9, "voice/cw/"),

    TT_FILE(10, "tt/file/"),

    VIDEO_ASYNC_FILE(11, "video/async/file");


    /**
     * id
     */
    private final Integer id;

    /**
     * 文件夹名称
     */
    private final String name;

    public static OSSYunJiSpeechFolderEnum getFolder(Integer id) {
        return Stream.of(OSSYunJiSpeechFolderEnum.values()).filter(item -> item.getId().equals(id)).findFirst().orElseThrow(() -> new BusinessException("未找到对应文件夹"));
    }

    public static OSSYunJiSpeechFolderEnum getFolder(String name) {
        return Stream.of(OSSYunJiSpeechFolderEnum.values()).filter(item -> item.getName().equals(name)).findFirst().orElseThrow(() -> new BusinessException("未找到对应文件夹"));
    }
}
