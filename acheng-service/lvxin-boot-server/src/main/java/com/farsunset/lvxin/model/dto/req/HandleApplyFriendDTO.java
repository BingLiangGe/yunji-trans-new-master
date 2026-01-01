package com.farsunset.lvxin.model.dto.req;

import java.io.Serializable;

/**
 * 处理好友申请
 */
public class HandleApplyFriendDTO implements Serializable {

    /**
     * 申请id
     */
    private String applyId;

    /**
     * 申请状态（1：已申请，2：已通过，3：已拒绝）
     */
    private Integer status;


    public String getApplyId() {
        return applyId;
    }

    public void setApplyId(String applyId) {
        this.applyId = applyId;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
