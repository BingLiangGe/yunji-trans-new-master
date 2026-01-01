package com.yunji.mapper;

import com.yunji.model.UserLoginRelation;
import com.yunji.model.UserMember;

/**
 * 用户关系
 */
public interface UserLoginRelationMapper {
    int deleteByPrimaryKey(Integer id);

    int insert(UserLoginRelation record);

    int insertSelective(UserLoginRelation record);

    UserLoginRelation selectByPrimaryKey(Integer id);

    int updateByPrimaryKeySelective(UserLoginRelation record);

    int updateByPrimaryKey(UserLoginRelation record);

    UserLoginRelation selectByLoginUuid(String loginUuid);
}