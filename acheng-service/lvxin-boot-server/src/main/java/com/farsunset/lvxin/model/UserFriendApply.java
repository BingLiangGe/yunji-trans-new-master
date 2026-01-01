package com.farsunset.lvxin.model;

import javax.persistence.*;
import java.io.Serializable;

/**
 * 用户好友申请表
 */
@Entity
@Table(name = "t_user_friend_apply")
public class UserFriendApply implements Serializable {

    @Id
    @Column(name = "id")
    private String id;

    /**
     * 申请人账号
     */
    @Column(name = "apply_acct", length = 32, unique = true, nullable = false)
    private String applyAcct;

    /**
     * 好友账号
     */
    @Column(name = "friend_acct", length = 32, unique = true, nullable = false)
    private String friendAcct;

    /**
     * 申请状态（1：已申请，2：已通过，3：已拒绝）
     */
    @Column(name = "status", length = 2, nullable = false)
    private Integer status;

    /**
     * 创建时间
     */
    @Column(name = "timestamp", length = 13, nullable = false)
    private Long timestamp;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getApplyAcct() {
        return applyAcct;
    }

    public void setApplyAcct(String applyAcct) {
        this.applyAcct = applyAcct;
    }

    public String getFriendAcct() {
        return friendAcct;
    }

    public void setFriendAcct(String friendAcct) {
        this.friendAcct = friendAcct;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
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
                "applyAcct:" + "'" + (applyAcct == null ? "" : applyAcct) + "'" +
                "," + "friendAcct:" + "'" + (friendAcct == null ? "" : friendAcct) + "'" +
                "," + "timestamp:" + "'" + (timestamp == null ? "" : timestamp) + "'" +
                "," + "status:" + "'" + (status == null ? "" : status) + "'" +
                "}";
    }
}
