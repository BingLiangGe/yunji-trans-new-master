package com.farsunset.lvxin.model.dto.req;

import java.io.Serializable;

/**
 * 修改好友数据(备注或屏蔽消息)
 */
public class EditFriendInfoDTO implements Serializable {

    /**
     * 好友账号
     */
    private String friendAccount;

    /**
     * 备注
     */
    private String remark;

    /**
     * 是否屏蔽（false:否，true：是）
     */
    private Boolean isRemind;

    public String getFriendAccount() {
        return friendAccount;
    }

    public void setFriendAccount(String friendAccount) {
        this.friendAccount = friendAccount;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public Boolean getIsRemind() {
        return isRemind;
    }

    public void setIsRemind(Boolean isRemind) {
        this.isRemind = isRemind;
    }
}
