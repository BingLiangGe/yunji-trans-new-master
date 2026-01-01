package cn.acheng1314.youdao.enums;

import lombok.Getter;

@Getter
public enum YoudaoEnum {



    translate("/translate", "/api", "文本翻译"),
    tts("/tts", "/ttsapi", "语音合成"),
    asr("/asr", "/asrapi", "语音识别"),
    ocr("/ocr", "/ocrapi", "图片识别"),
    file_upload("/file_trans/upload", "/file_trans/upload", "文档上传"),
    file_query("/file_trans/query","/file_trans/query","文档查询"),
    file_download("/file_trans/download","/file_trans/download","文档下载");

    private String action;
    private String type;
    private String description;

    YoudaoEnum(String action, String type, String description) {
        this.action = action;
        this.type = type;
        this.description = description;
    }
}
