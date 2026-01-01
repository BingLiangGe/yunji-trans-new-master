package com.yunji.vo;

import java.util.Date;

import lombok.Data;

@Data
public class ImEventListVo {

//    private Integer id;
    /**
     * 事件的id
     */
    private String eventUid;
    private String faccid;
    private String fName;
    private String fIcon;

    private String tName;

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
    /**
     * 创建时间
     */
    private Long createTime;

    private String imgUrl;


}