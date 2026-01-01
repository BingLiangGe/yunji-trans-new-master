package cn.acheng1314.device.vo;

import lombok.Data;

@Data
public class ShareTextVO {

    private String isLeft;

    private String time;

    //无翻译情况下，只有一条文本记录
    private String text;

    //有翻译 源文本
    private String fromText;

    //有翻译 目标文本
    private String toText;

    private String fromId;

    private String toId;

    private String fromImg;

    private String toImg;

    private String fromName;

    private String toName;

    private boolean isEnd;
}
