package cn.acheng1314.device.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Getter
public enum AppSystemCodeEnum {

    //乐聊
    CHAT("乐聊"),
    //同声传译
    STN("同声传译"),
    //对话翻译
    ATS("对话翻译"),
    //拍照翻译
    OCR("拍照翻译"),
    //录音转写
    TRANS_RECORD("录音转写"),
    //语音速记
    ASR("语音速记"),
    AWU("数据预热"),
    //文本转写
    TT("文本翻译"),
    //文档翻译
    DOC("文档翻译"),
    //充值
    TOP_UP("充值"),
    //关于
    ABOUT("关于"),
    //使用记录
    RECORD("使用记录"),
    //保修服务
    WARRANTY("保修服务"),
    //帮助说明
    HELP("使用说明");

    private final String value;

    AppSystemCodeEnum(String value) {
        this.value = value;
    }

    public static AppSystemCodeEnum getByName(String name) {
        AppSystemCodeEnum[] values = AppSystemCodeEnum.values();
        for (AppSystemCodeEnum value : values) {
            if (value.name().equals(name)) {
                return value;
            }
        }
        return null;
    }

    public static List<String> getNames(){
        return Arrays.stream(AppSystemCodeEnum.values()).map(Enum::name).collect(Collectors.toList());
    }
}
