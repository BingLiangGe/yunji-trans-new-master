package com.farsunset.lvxin.model;

import java.io.Serializable;

/**
 * 用户好友表
 */
public class UserFriend implements Serializable {

    /**
     * 用户账号
     */
    private String userAcct;

    /**
     * 好友账号
     */
    private String friendAcct;

    /**
     * 备注
     */
    private String remark;

    /**
     * 是否屏蔽（false:否，true：是）
     */
    private Boolean isRemind;

    /**
     * 创建时间
     */
    private Long timestamp;

    public String getUserAcct() {
        return userAcct;
    }

    public void setUserAcct(String userAcct) {
        this.userAcct = userAcct;
    }

    public String getFriendAcct() {
        return friendAcct;
    }

    public void setFriendAcct(String friendAcct) {
        this.friendAcct = friendAcct;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public Boolean getRemind() {
        return isRemind;
    }

    public void setRemind(Boolean remind) {
        isRemind = remind;
    }

    public Long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Long timestamp) {
        this.timestamp = timestamp;
    }

    @Override
    public String toString() {
        return "{" +
                "userAcct:" + "'" + (userAcct == null ? "" : userAcct) + "'" +
                "," + "friendAcct:" + "'" + (friendAcct == null ? "" : friendAcct) + "'" +
                "," + "remark:" + "'" + (remark == null ? "" : remark) + "'" +
                "," + "isRemind:" + "'" + (isRemind == null ? "" : isRemind) + "'" +
                "," + "timestamp:" + "'" + (timestamp == null ? "" : timestamp) + "'" +
                "}";
    }
}
