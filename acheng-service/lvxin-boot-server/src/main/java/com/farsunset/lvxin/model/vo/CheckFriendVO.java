package com.farsunset.lvxin.model.vo;

import com.farsunset.lvxin.model.User;

import java.io.Serializable;

/**
 * 检查是否为好友
 */
public class CheckFriendVO implements Serializable {

    private User friendDetail;

    private Integer opStatus;

    public User getFriendDetail() {
        return friendDetail;
    }

    public void setFriendDetail(User friendDetail) {
        this.friendDetail = friendDetail;
    }

    public Integer getOpStatus() {
        return opStatus;
    }

    public void setOpStatus(Integer opStatus) {
        this.opStatus = opStatus;
    }
}
