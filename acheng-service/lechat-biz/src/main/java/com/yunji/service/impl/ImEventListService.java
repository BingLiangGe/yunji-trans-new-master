/*
 * ImEventListMapper.java
 * Copyright(C) 20xx-2015 ������ά��Ϣ�ɷ����޹�˾
 * All rights reserved.
 * -----------------------------------------------
 * 2019-11-06 Created
 */
package com.yunji.service.impl;

import com.yunji.common.base.BaseService;
import com.yunji.dto.ImEventListDto;
import com.yunji.mapper.ImEventListMapper;
import com.yunji.model.ImEventList;
import com.yunji.model.ImGroupDetail;
import com.yunji.utils.SnowflakeIdWorker;
import com.yunji.vo.ImEventListVo;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@AllArgsConstructor
public class ImEventListService extends BaseService {

    private ImEventListMapper imEventListMapper;
    @Autowired
    private ImGroupService imGroupService;
    @Autowired
    private ImGroupDetailService imGroupDetailService;

    public int insert(ImEventList record) {
        return imEventListMapper.insert(record);
    }

    public int update(ImEventList record) {
        return imEventListMapper.update(record);
    }

    public int delete(Integer id) {
        return imEventListMapper.delete(id);
    }

    public int countParam(Map param) {
        return imEventListMapper.countParam(param);
    }

    public ImEventList selectById(Integer id) {
        return imEventListMapper.selectById(id);
    }

    public List<ImEventList> selectParam(Map param) {
        return imEventListMapper.selectParam(param);
    }

    public List<ImEventList> selectParam_page(Map param) {
        return imEventListMapper.selectParam_page(param);
    }

    public List<ImEventList> selectEventList(String accid) {
        return imEventListMapper.selectEventList(accid);
    }

    public int insertByBatch(List<ImEventList> list) {
        return imEventListMapper.insertByBatch(list);
    }

    @Transactional
    public int addEvent(ImEventListDto dto) {
        SnowflakeIdWorker idWorker = new SnowflakeIdWorker(0, 0);
        if (dto.getEventType() == 1) {

            long uid = idWorker.nextId();
            String eventUid = Long.toString(uid);

            ImEventList event = new ImEventList();

            event.setAccid(dto.getAccid());
            event.setFaccid(dto.getFaccid());
            event.setEventMessage(dto.getEventMessage());
            event.setAreadFlag((byte) 1);
            event.setFreadFlag((byte) 0);
            event.setEventType(dto.getEventType());
            event.setEventUid(eventUid);
            event.setTid(dto.getTid());
            event.setCreateTime(System.currentTimeMillis());
            int count = this.insert(event);

            return count;
        } else if (dto.getEventType() == 2) {

            List<ImGroupDetail> groupDetailList = imGroupDetailService.selectGroupDetailListByTid(dto.getTid());

            List<ImEventList> groupEventList = new ArrayList<ImEventList>();
            for (ImGroupDetail detail : groupDetailList) {
                if (dto.getAccid().equals(detail.getAccid())) {
                    continue;
                }

                long uid = idWorker.nextId();
                String eventUid = Long.toString(uid);
                ImEventList event = new ImEventList();
                event.setAccid(dto.getAccid());
                event.setFaccid(detail.getAccid());
                event.setEventMessage(dto.getEventMessage());
                event.setAreadFlag((byte) 1);
                event.setFreadFlag((byte) 0);
                event.setEventType(dto.getEventType());
                event.setEventUid(eventUid);
                event.setTid(dto.getTid());
                event.setCreateTime(System.currentTimeMillis());
                groupEventList.add(event);
            }

            int count = this.insertByBatch(groupEventList);

            return count;

        }

        return 0;

    }


    public List<ImEventListVo> selectMyEventList(ImEventListDto dto) {


        List<ImEventList> myEventList = this.selectEventList(dto.getAccid());
        List<ImEventListVo> returnEventList = new ArrayList<ImEventListVo>();
        Map<String, Object> map = new HashMap<String, Object>();
        for (ImEventList event : myEventList) {
            ImEventListVo vo = new ImEventListVo();
            if (dto.getAccid().equals(event.getAccid())) {//accid是本人，接收者的id就是
                vo.setFaccid(event.getFaccid());
                vo.setFName(event.getfName());
                vo.setFIcon(event.getfIcon());
            } else {
                vo.setFaccid(event.getAccid());
                vo.setFName(event.getaName());
                vo.setFIcon(event.getaIcon());
            }
            vo.setTid(event.getTid());
            vo.setTName(event.gettName());
            //如果要有头像在这里要设置头像
            vo.setEventType(event.getEventType());
            vo.setEventMessage(event.getEventMessage());
            vo.setEventUid(event.getEventUid());
            vo.setCreateTime(event.getCreateTime());
            if (map.containsKey(vo.getFaccid())) {
                continue;
            }
            map.put(vo.getFaccid(), vo);
            returnEventList.add(vo);
        }

        return returnEventList;

    }


}