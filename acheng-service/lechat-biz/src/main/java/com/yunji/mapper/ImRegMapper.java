package com.yunji.mapper;

import java.util.List;
import java.util.Map;

import com.yunji.model.ImReg;

/**
 * im注册
 */
public interface ImRegMapper {
    int deleteByPrimaryKey(Integer id);

    int insert(ImReg record);

    int insertSelective(ImReg record);

    ImReg selectByPrimaryKey(Integer id);

    int updateByPrimaryKeySelective(ImReg record);

    int updateByPrimaryKey(ImReg record);

    ImReg selectByMemberUuid(String memberUuid);

    ImReg selectByAccid(String accId);

    List<ImReg> searchByIdAndNameAndMobile(Map<String, Object> map);

    List<ImReg> selectMyFriendByAccid(Map<String, Object> map);

    List<ImReg> searchMyFriendByAccid(Map<String, Object> map);

}