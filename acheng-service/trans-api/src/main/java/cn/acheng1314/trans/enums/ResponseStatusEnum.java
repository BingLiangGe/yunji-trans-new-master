package cn.acheng1314.trans.enums;

import lombok.Getter;

@Getter
public enum ResponseStatusEnum {

    SERVER_ERROR(500, "服务异常"),

    //-------------------------云管家充值状态----------------------
    NOT_ENOUGH_BALANCE(1001, "余额不足"),
    NOT_ENOUGH_TIMES(1002, "次数不足"),
    CANT_USE_VIP(1003, "无法使用会员服务"),


    // ----------------------ws服务--------------------
    INACTIVE(2001, "未激活"),
    NOT_FOUND_DEVICE(2002, "未找到设备"),
    NOT_FOUND_DEVICE_TYPE(2003, "未找到设备类型"),
    REPEATED_CONNECTION(2004, "重复连接"),
    INITIALIZE(2005, "初始化中"),
    CLOSE_CONNECT(2006, "连接关闭"),


    // -------------------翻译状态---------------------
    ASR_TRANS_FAIL(3001, "音频识别失败"),
    TT_TRANS_FAIL(3002, "文本翻译失败"),
    TTS_TRANS_FAIL(3003, "音频合成失败"),
    SEQ_EXISTING(3004, "seq已存在，请更换seq重新尝试"),
    SEQ_NOT_BLANK(3005, "seq不能为空"),
    FLAG_NOT_BLANK(3007, "flag不能为空"),
    TRANS_SERVER_NOT_FOUND(3009, "未找到对应的语音识别服务"),
    AUDIO_FORMAT_FAIL(3010, "音频格式有误"),
    SOURCE_LANG_NOT_FOUND(3011, "源语言暂不支持"),
    TARGET_LANG_NOT_FOUND(3006, "目标语言暂不支持");

    private final int code;

    private final String message;

    ResponseStatusEnum(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
