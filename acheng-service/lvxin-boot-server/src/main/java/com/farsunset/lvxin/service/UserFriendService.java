package com.farsunset.lvxin.service;

import com.farsunset.lvxin.model.User;
import com.farsunset.lvxin.model.UserFriend;
import com.farsunset.lvxin.model.UserFriendApply;
import com.farsunset.lvxin.model.dto.req.EditFriendInfoDTO;

import java.util.List;

public interface UserFriendService {

    List<UserFriend> findAllFriendList(String userAcct, String tbSuffix);

    Boolean delFriend(User user, User friendUser);

    Boolean editFriendInfo(EditFriendInfoDTO dto, String account, String tbSuffix);

    boolean addFriend(UserFriendApply apply);

    boolean checkHasFriend(String friendAccount, String account, String tbSuffix);

}
