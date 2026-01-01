package com.yunji.mapper;

import java.util.List;
import java.util.Map;

import com.yunji.model.ImGroupDetail;
import org.apache.ibatis.annotations.Param;

/**
 * 组成员，明细
 */
public interface ImGroupDetailMapper {
    int deleteByPrimaryKey(Integer id);

    int insert(ImGroupDetail record);

    int insertSelective(ImGroupDetail record);

    ImGroupDetail selectByPrimaryKey(Integer id);

    int updateByPrimaryKeySelective(ImGroupDetail record);

    int updateByPrimaryKey(ImGroupDetail record);

    int insertByBatch(List<ImGroupDetail> list);

    List<ImGroupDetail> selectGroupDetailListByGroupUid(String groupUid);

    List<ImGroupDetail> selectGroupDetailListByTid(String tid);

    int countGroupDetailListByGroupUid(String groupUid);

    int countGroupDetailListByTid(String tid);

    int deleteByTid(String tid);

    int deleteByGroupId(String groupUid);

    int batchDeleteByTidAndAccid(List<ImGroupDetail> list);

    ImGroupDetail selectOneByTidAndAccid(@Param("tid") String tid, @Param("accid") String accid);


}