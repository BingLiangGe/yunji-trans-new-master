package com.farsunset.lvxin.model.dto.req;

import com.farsunset.lvxin.model.UserFriendApply;

import java.io.Serializable;
import java.util.List;

/**
 * 好友申请参数
 */
public class FriendApplyDTO implements Serializable {

    /**
     * 添加好友列表
     */
    private List<UserFriendApply> addFriendList;

    /**
     * 申请好友列表
     */
    private List<UserFriendApply> applyFriendList;


    public List<UserFriendApply> getAddFriendList() {
        return addFriendList;
    }

    public void setAddFriendList(List<UserFriendApply> addFriendList) {
        this.addFriendList = addFriendList;
    }

    public List<UserFriendApply> getApplyFriendList() {
        return applyFriendList;
    }

    public void setApplyFriendList(List<UserFriendApply> applyFriendList) {
        this.applyFriendList = applyFriendList;
    }
}
