package cn.acheng1314.device.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 文件类型枚举
 */
@Getter
@AllArgsConstructor
public enum FileTypeEnum {

    VOICE("VOICE", "语音"),
    TXT("TXT", "文本"),
    XML("XML", "数据"),
    PIC("PIC", "图片");

    /**
     * code码
     */
    private final String code;

    /**
     * 描述
     */
    private final String desc;
}
