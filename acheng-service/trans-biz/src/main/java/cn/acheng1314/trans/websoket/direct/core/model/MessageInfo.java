package cn.acheng1314.trans.websoket.direct.core.model;

import lombok.Getter;

@Getter
public class MessageInfo {

    /**
     * 业务类型
     */
    private String type;

    /**
     * 请求唯一标识
     */
    private String seq;

    /**
     * 是否成功
     */
    private boolean success;

    /**
     * 失败消息
     */
    private String msg;

    /**
     * 返回数据
     */
    private String data;

    /**
     * 是否是最后一句
     */
    private Integer isLast;

    public MessageInfo isLast(Integer isLast) {
        this.isLast = isLast;
        return this;
    }


    public static MessageInfo fail(String type, String seq, String msg) {
        MessageInfo messageInfo = new MessageInfo();
        messageInfo.msg = msg;
        messageInfo.seq = seq;
        messageInfo.type = type;
        return messageInfo;
    }

    public static MessageInfo success(String type, String seq, String data) {
        MessageInfo messageInfo = new MessageInfo();
        messageInfo.data = data;
        messageInfo.seq = seq;
        messageInfo.type = type;
        messageInfo.success = true;
        return messageInfo;
    }
}
