package com.yunji.mapper;

import com.yunji.model.UserJpush;

/**
 * 用户极光推送，目前还没有用
 */
public interface UserJpushMapper {
    int deleteByPrimaryKey(Long id);

    int insert(UserJpush record);

    int insertSelective(UserJpush record);

    UserJpush selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(UserJpush record);

    int updateByPrimaryKey(UserJpush record);
}