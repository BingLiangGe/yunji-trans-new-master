
package com.yunji.model;

/**
 * im消息列表
 *
 * @author
 * @version 1.0 2019-11-12
 */
public class ImEventList {

    private Integer id;
    /**
     * 事件的id
     */
    private String eventUid;
    private String accid;
    private String aName;
    private String aIcon;
    private String fName;
    private String fIcon;
    private String faccid;
    private String tid;
    private String tName;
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

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getEventUid() {
        return eventUid;
    }

    public void setEventUid(String eventUid) {
        this.eventUid = eventUid == null ? null : eventUid.trim();
    }

    public String getAccid() {
        return accid;
    }

    public void setAccid(String accid) {
        this.accid = accid == null ? null : accid.trim();
    }

    public String getFaccid() {
        return faccid;
    }

    public void setFaccid(String faccid) {
        this.faccid = faccid == null ? null : faccid.trim();
    }

    public String getTid() {
        return tid;
    }

    public void setTid(String tid) {
        this.tid = tid == null ? null : tid.trim();
    }

    public Integer getEventType() {
        return eventType;
    }

    public void setEventType(Integer eventType) {
        this.eventType = eventType;
    }

    public String getEventMessage() {
        return eventMessage;
    }

    public void setEventMessage(String eventMessage) {
        this.eventMessage = eventMessage == null ? null : eventMessage.trim();
    }

    public Byte getAreadFlag() {
        return areadFlag;
    }

    public void setAreadFlag(Byte areadFlag) {
        this.areadFlag = areadFlag;
    }

    public Byte getFreadFlag() {
        return freadFlag;
    }

    public void setFreadFlag(Byte freadFlag) {
        this.freadFlag = freadFlag;
    }

    public Long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Long createTime) {
        this.createTime = createTime;
    }

    public String getaName() {
        return aName;
    }

    public void setaName(String aName) {
        this.aName = aName;
    }

    public String getaIcon() {
        return aIcon;
    }

    public void setaIcon(String aIcon) {
        this.aIcon = aIcon;
    }

    public String getfName() {
        return fName;
    }

    public void setfName(String fName) {
        this.fName = fName;
    }

    public String getfIcon() {
        return fIcon;
    }

    public void setfIcon(String fIcon) {
        this.fIcon = fIcon;
    }

    public String gettName() {
        return tName;
    }

    public void settName(String tName) {
        this.tName = tName;
    }

}