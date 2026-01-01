package com.yunji.mapper;

import java.util.List;
import java.util.Map;

import com.yunji.model.UserMember;

/**
 * 用户
 */
public interface UserMemberMapper {
    /**
     * 删除
     *
     * @param id
     * @return
     */
    int deleteByPrimaryKey(Long id);

    /**
     * 添加
     *
     * @param record
     * @return
     */
    int insert(UserMember record);

    /**
     * 添加
     *
     * @param record
     * @return
     */
    int insertSelective(UserMember record);

    /**
     * 主键查询
     *
     * @param id
     * @return
     */
    UserMember selectByPrimaryKey(Long id);

    /**
     * 更新
     *
     * @param record
     * @return
     */
    int updateByPrimaryKeySelective(UserMember record);

    /**
     * 更新
     *
     * @param record
     * @return
     */
    int updateByPrimaryKey(UserMember record);

    /**
     * 根据用户uid查用户
     *
     * @param memberUid
     * @return
     */
    UserMember selectOneByMemberUid(String memberUid);

    /**
     * 搜索用户
     *
     * @param map
     * @return
     */
    List<UserMember> searchUser(Map<String, Object> map);

    /**
     * 搜索我的好友
     *
     * @param map
     * @return
     */
    List<UserMember> searchMyFriendByMemberId(Map<String, Object> map);

    /**
     * 查询我的好友
     *
     * @param map
     * @return
     */
    List<UserMember> selectMyFriendByMemberId(Map<String, Object> map);

    /**
     * 查询我的群
     *
     * @param map
     * @return
     */
    List<UserMember> selectGroupByMemberId(Map<String, Object> map);
}