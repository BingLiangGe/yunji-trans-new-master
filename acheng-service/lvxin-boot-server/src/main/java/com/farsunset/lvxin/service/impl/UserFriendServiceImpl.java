package com.farsunset.lvxin.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.farsunset.lvxin.model.User;
import com.farsunset.lvxin.model.UserFriend;
import com.farsunset.lvxin.model.UserFriendApply;
import com.farsunset.lvxin.model.dto.req.EditFriendInfoDTO;
import com.farsunset.lvxin.service.UserFriendApplyService;
import com.farsunset.lvxin.service.UserFriendService;
import com.farsunset.lvxin.service.UserService;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.transaction.Transactional;
import java.util.ArrayList;
import java.util.List;

/**
 * 用户好友服务类
 */
@Service
public class UserFriendServiceImpl implements UserFriendService {

    @PersistenceContext
    private EntityManager em;

    @Autowired
    private UserService userService;

    @Autowired
    private UserFriendApplyService userFriendApplyService;

    /**
     * 查询所有用户
     *
     * @param userAcct 用户账号
     * @param tbSuffix 表后缀
     * @return
     */
    @Override
    public List<UserFriend> findAllFriendList(String userAcct, String tbSuffix) {
        String sql = "select * from t_user_friend" + tbSuffix + " where user_acct = :userAcct ";
        Query query = em.createNativeQuery(sql).setParameter("userAcct", userAcct);
        List queryList = query.getResultList();
        if (CollectionUtils.isEmpty(queryList)) {
            return new ArrayList<UserFriend>();
        }
        List<UserFriend> result = new ArrayList<>();
        for (Object o : queryList) {
            JSONArray array = JSONArray.parseArray(JSONObject.toJSONString(o));
            UserFriend friend = new UserFriend();
            friend.setUserAcct(array.getString(0));
            friend.setFriendAcct(array.getString(1));
            friend.setRemark(array.getString(2));
            friend.setRemind(array.getBoolean(3));
            friend.setTimestamp(array.getLong(4));
            result.add(friend);
        }
        return result;
    }

    /**
     * 删除好友
     *
     * @param user
     * @param friendUser
     */
    @Transactional
    @Override
    public Boolean delFriend(User user, User friendUser) {
        try {
            this.delFriend(user.getAccount(), friendUser.getAccount(), user.getTbSuffix());
            this.delFriend(friendUser.getAccount(), user.getAccount(), friendUser.getTbSuffix());
            return Boolean.TRUE;
        } catch (Exception e) {
            throw new RuntimeException("删除好友失败");
        }
    }

    /**
     * 删除好友
     *
     * @param account
     * @param friendAccount
     * @param tbSuffix
     * @throws Exception
     */
    private void delFriend(String account, String friendAccount, String tbSuffix) throws Exception {
        String sql = "delete from t_user_friend" + tbSuffix + " where user_acct = :userAcct and friend_acct = :friendAcct";
        Query query = em.createNativeQuery(sql)
                .setParameter("userAcct", account)
                .setParameter("friendAcct", friendAccount);
        int i = query.executeUpdate();
        if (i < 1) {
            throw new Exception("删除好友失败");
        }
    }

    /**
     * 修改备注及屏蔽消息
     *
     * @param dto
     * @param account
     */
    @Transactional
    @Override
    public Boolean editFriendInfo(EditFriendInfoDTO dto, String account, String tbSuffix) {
        String sql;
        Query query;
        if (StringUtils.isNotBlank(dto.getRemark())) {
            sql = "update t_user_friend" + tbSuffix + " set remark = :remark where user_acct = :userAcct and friend_acct = :friendAcct";
            query = em.createNativeQuery(sql)
                    .setParameter("remark", dto.getRemark());
        } else {
            sql = "update t_user_friend" + tbSuffix + " set is_remind = :isRemind where user_acct = :userAcct and friend_acct = :friendAcct";
            query = em.createNativeQuery(sql)
                    .setParameter("isRemind", dto.getIsRemind());
        }
        query.setParameter("userAcct", account)
                .setParameter("friendAcct", dto.getFriendAccount());
        int i = query.executeUpdate();
        if (i > 0) {
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }

    /**
     * 添加好友信息
     *
     * @return
     */
    @Transactional
    @Override
    public boolean addFriend(UserFriendApply apply) {
        userFriendApplyService.updateApplyStatus(apply.getId(), apply.getStatus());
        switch (apply.getStatus()) {
            case 2:
                User user = userService.get(apply.getApplyAcct());
                User friendUser = userService.get(apply.getFriendAcct());
                if (!checkHasFriend(friendUser.getAccount(), user.getAccount(), user.getTbSuffix())) {
                    UserFriend friend = this.addFriend(friendUser.getAccount(), user.getAccount(), user.getTbSuffix());
                    if (null == friend) {
                        throw new RuntimeException("添加好友失败！");
                    }
                }
                if (!checkHasFriend(user.getAccount(), friendUser.getAccount(), friendUser.getTbSuffix())) {
                    UserFriend friend1 = this.addFriend(user.getAccount(), friendUser.getAccount(), friendUser.getTbSuffix());
                    if (null == friend1) {
                        throw new RuntimeException("添加好友失败！");
                    }
                }
                return true;
            case 3:
                return true;
            default:
                return false;
        }
    }

    /**
     * 添加好友
     *
     * @param friendAccount
     * @param account
     * @param tbSuffix
     * @return
     */
    private UserFriend addFriend(String friendAccount, String account, String tbSuffix) {
        String insertSql = "insert into t_user_friend" + tbSuffix + " set user_acct = :userAcct, friend_acct = :friendAcct,timestamp = :timestamp";
        Query insertQuery = em.createNativeQuery(insertSql)
                .setParameter("userAcct", account)
                .setParameter("friendAcct", friendAccount)
                .setParameter("timestamp", System.currentTimeMillis());
        int executeUpdate = insertQuery.executeUpdate();
        if (executeUpdate > 0) {
            UserFriend friend = new UserFriend();
            friend.setFriendAcct(friendAccount);
            friend.setUserAcct(account);
            friend.setTimestamp(System.currentTimeMillis());
            return friend;
        } else {
            return null;
        }
    }


    /**
     * 检验好友是否存在
     *
     * @param friendAccount
     * @param account
     * @param tbSuffix
     * @return true:已存在，false：不存在
     */
    @Override
    public boolean checkHasFriend(String friendAccount, String account, String tbSuffix) {
        String sql = "select * from t_user_friend" + tbSuffix + " where user_acct = :userAcct and friend_acct = :friendAcct";
        Query query = em.createNativeQuery(sql)
                .setParameter("userAcct", account)
                .setParameter("friendAcct", friendAccount);
        List resultList = query.getResultList();
        if (CollectionUtils.isEmpty(resultList)) {
            return false;
        }
        return true;
    }
}
