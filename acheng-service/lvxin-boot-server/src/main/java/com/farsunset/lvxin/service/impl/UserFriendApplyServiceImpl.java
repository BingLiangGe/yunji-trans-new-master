package com.farsunset.lvxin.service.impl;

import com.farsunset.lvxin.model.UserFriendApply;
import com.farsunset.lvxin.model.dto.req.FriendApplyDTO;
import com.farsunset.lvxin.repository.UserFriendApplyRepository;
import com.farsunset.lvxin.service.UserFriendApplyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class UserFriendApplyServiceImpl implements UserFriendApplyService {

    @Autowired
    private UserFriendApplyRepository userFriendApplyRepository;

    @Override
    public UserFriendApply getApplyById(String applyId) {
        return userFriendApplyRepository.getFriendById(applyId);
    }

    /**
     * 添加好友申请
     *
     * @param friendAccount
     * @param account
     * @return
     */
    @Override
    public UserFriendApply addFriendApply(String friendAccount, String account) {
        UserFriendApply apply = new UserFriendApply();
        apply.setId(UUID.randomUUID().toString().replace("-", ""));
        apply.setFriendAcct(friendAccount);
        apply.setApplyAcct(account);
        apply.setStatus(1);
        apply.setTimestamp(System.currentTimeMillis());
        userFriendApplyRepository.save(apply);
        return apply;
    }

    @Override
    public void updateApplyStatus(String id, Integer status) {
        userFriendApplyRepository.updateApplyStatus(id, status);
    }

    /**
     * 查询添加申请/申请好友列表
     *
     * @param account
     * @return
     */
    @Override
    public FriendApplyDTO queryAddOrApplyFriendList(String account) {
        List<UserFriendApply> addFriendList = userFriendApplyRepository.findAddFriend(account);
        List<UserFriendApply> applyFriendList = userFriendApplyRepository.findApplyFriend(account);
        FriendApplyDTO dto = new FriendApplyDTO();
        dto.setAddFriendList(addFriendList);
        dto.setApplyFriendList(applyFriendList);
        return dto;
    }

    @Override
    public UserFriendApply queryFriendApplyWithStatus(String friendAccount, String account, int status) {
        return userFriendApplyRepository.queryFriendApplyWithStatus(friendAccount, account, status);
    }

    @Override
    public UserFriendApply queryFriendApply(String account, String friendAccount) {
        return userFriendApplyRepository.queryFriendApply(account, friendAccount);
    }

}
