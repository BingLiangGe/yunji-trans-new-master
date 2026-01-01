package com.yunji.mapper;

import com.yunji.model.ImFriendApplyRecord;

import java.util.List;
import java.util.Map;

public interface ImFriendApplyRecordMapper {
    ImFriendApplyRecord getOneApplyRecord(Map<String, Object> param);

    int insertApplyRecord(ImFriendApplyRecord record);

    int updateApplyRecordType(ImFriendApplyRecord record);

    List<ImFriendApplyRecord> selectMyFriendApply(Map<String, Object> map);

    int deleteApplyRecord(Map<String, Object> map);

    int countMyFriendApply(String faccid);
}
