package com.yunji.service.impl;

import com.yunji.common.base.BaseService;
import com.yunji.mapper.ImGroupDetailMapper;
import com.yunji.model.ImGroupDetail;
import lombok.AllArgsConstructor;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class ImGroupDetailService extends BaseService {

    ImGroupDetailMapper imGroupDetailMapper;

    public int deleteByPrimaryKey(Integer id) {
        return imGroupDetailMapper.deleteByPrimaryKey(id);
    }

    public int insert(ImGroupDetail record) {
        return imGroupDetailMapper.insert(record);
    }

    public int insertSelective(ImGroupDetail record) {
        return imGroupDetailMapper.insertSelective(record);
    }

    public ImGroupDetail selectByPrimaryKey(Integer id) {
        return imGroupDetailMapper.selectByPrimaryKey(id);
    }

    public int updateByPrimaryKeySelective(ImGroupDetail record) {
        return imGroupDetailMapper.updateByPrimaryKeySelective(record);
    }

    public int updateByPrimaryKey(ImGroupDetail record) {
        return imGroupDetailMapper.updateByPrimaryKey(record);
    }

    public int insertByBatch(List<ImGroupDetail> list) {
        return imGroupDetailMapper.insertByBatch(list);
    }


    public List<ImGroupDetail> selectGroupDetailListByGroupUid(String groupUid) {
        return imGroupDetailMapper.selectGroupDetailListByGroupUid(groupUid);
    }

    public List<ImGroupDetail> selectGroupDetailListByTid(String tid) {
        return imGroupDetailMapper.selectGroupDetailListByTid(tid);
    }

    public int countGroupDetailListByGroupUid(String groupUid) {
        return imGroupDetailMapper.countGroupDetailListByGroupUid(groupUid);
    }

    public int countGroupDetailListByTid(String tid) {
        return imGroupDetailMapper.countGroupDetailListByTid(tid);
    }

    public int deleteByTid(String tid) {
        return imGroupDetailMapper.deleteByTid(tid);
    }

    public int deleteByGroupId(String groupUid) {
        return imGroupDetailMapper.deleteByGroupId(groupUid);
    }

    public int batchDeleteByTidAndAccid(List<ImGroupDetail> list) {
        return imGroupDetailMapper.batchDeleteByTidAndAccid(list);
    }

    public ImGroupDetail selectOneByTidAndAccid(@Param("tid") String tid, @Param("accid") String accid) {
        return imGroupDetailMapper.selectOneByTidAndAccid(tid, accid);
    }
}