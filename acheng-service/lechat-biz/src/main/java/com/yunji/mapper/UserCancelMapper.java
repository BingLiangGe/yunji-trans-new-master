package com.yunji.mapper;

import com.yunji.model.UserCancel;

/**
 * 用户注销(现已弃)
 */
public interface UserCancelMapper {
    int deleteByPrimaryKey(Long id);

    int insert(UserCancel record);

    int insertSelective(UserCancel record);

    UserCancel selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(UserCancel record);

    int updateByPrimaryKey(UserCancel record);
}