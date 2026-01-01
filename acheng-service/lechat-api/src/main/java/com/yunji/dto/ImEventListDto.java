package com.yunji.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class ImEventListDto {

    private Integer id;
    /**
     * 事件的id
     */
    private String eventUid;
    @NotBlank(message = "消息发送者不能为空")
    private String accid;
    private String faccid;
    private String tid;
    /**
     * 事件类型1好友消息2群消息
     */
    private Integer eventType;
    /**
     * 事件消息
     */
    private String eventMessage;
    /**
     * 我的已读标识0未读1已读
     */
    private Byte areadFlag;
    /**
     * 朋友的已读标识0未读1已读
     */
    private Byte freadFlag;

}