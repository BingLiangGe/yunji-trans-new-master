package com.yunji.mapper;

import java.util.List;
import java.util.Map;

import com.yunji.model.ImFriend;

/**
 * 好友关系
 */
public interface ImFriendMapper {
    int deleteByPrimaryKey(Integer id);

    int insert(ImFriend record);

    int insertSelective(ImFriend record);

    ImFriend selectByPrimaryKey(Integer id);

    int updateByPrimaryKeySelective(ImFriend record);

    int updateByPrimaryKey(ImFriend record);

    List<ImFriend> selectMyFriendList(Map map);

    ImFriend selectFriendRelation(Map map);

    int deleteFriendRelcation(Map map);

    List<ImFriend> selectMyFriendApply(Map map);

    int countMyFriendApply(String faccid);

    List<ImFriend> selectMyAllFriendList(String accid);

    List<ImFriend> selectFriendApplyAll(String faccid);

    List<ImFriend> selectMyAllRelationList(String accid);
}