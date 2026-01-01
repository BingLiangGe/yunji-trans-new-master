package com.yunji.mapper;

import java.util.List;
import java.util.Map;

import com.yunji.model.ImGroup;

/**
 * 组群
 */
public interface ImGroupMapper {
    int deleteByPrimaryKey(Integer id);

    int insert(ImGroup record);

    int insertSelective(ImGroup record);

    ImGroup selectByPrimaryKey(Integer id);

    int updateByPrimaryKeySelective(ImGroup record);

    int updateByPrimaryKey(ImGroup record);

    List<ImGroup> selectMyJoinGroup(Map<String, Object> map);

    ImGroup selectByTid(String tid);

    ImGroup selectByGoupUuid(String groupUuid);

    int deleteByGroupId(String groupUuid);

    int deleteByTid(String tid);

    int updateByTidSelective(ImGroup record);
}