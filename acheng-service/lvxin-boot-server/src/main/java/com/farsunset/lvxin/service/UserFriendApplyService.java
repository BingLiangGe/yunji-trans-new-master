package com.farsunset.lvxin.service;

import com.farsunset.lvxin.model.UserFriendApply;
import com.farsunset.lvxin.model.dto.req.FriendApplyDTO;

public interface UserFriendApplyService {
    UserFriendApply getApplyById(String applyId);

    UserFriendApply addFriendApply(String friendAccount, String account);

    void updateApplyStatus(String id, Integer status);

    FriendApplyDTO queryAddOrApplyFriendList(String account);

    UserFriendApply queryFriendApplyWithStatus(String friendAccount, String account, int i);

    UserFriendApply queryFriendApply(String account, String friendAccount);
}
