package com.yunji.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yunji.model.UserLogin;
import org.apache.ibatis.annotations.Param;

/**
 * 用户登录
 */
public interface UserLoginMapper extends BaseMapper<UserLogin> {
    int deleteByPrimaryKey(Long id);

    int insert(UserLogin record);

    int insertSelective(UserLogin record);

    UserLogin selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(UserLogin record);

    int updateByPrimaryKey(UserLogin record);

    UserLogin selectUserByLoginName(String loginName);

    UserLogin selectUserByOpenId(String openId);

    UserLogin selectUserByLoginNamePassword(@Param("loginName") String loginName, @Param("loginPwd") String loginPwd);


}