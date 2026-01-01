package cn.acheng1314.xiaoniu.component;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class BinaryDecoderModel {
    //内容标识
    private final byte action;

    //请求唯一标识
    private final String seq;

    //消息体
    private final byte[] body;
}