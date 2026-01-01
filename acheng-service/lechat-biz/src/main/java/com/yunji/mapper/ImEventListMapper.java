/*
 * ImEventListMapper.java
 * Copyright(C) 20xx-2015 ������ά��Ϣ�ɷ����޹�˾
 * All rights reserved.
 * -----------------------------------------------
 * 2019-11-06 Created
 */
package com.yunji.mapper;

import com.yunji.model.ImEventList;

import java.util.List;
import java.util.Map;

/**
 * 事件列表mybatis
 */
public interface ImEventListMapper {
    int insert(ImEventList record);

    int update(ImEventList record);

    int delete(Integer id);

    int countParam(Map param);

    ImEventList selectById(Integer id);

    List<ImEventList> selectParam(Map param);

    List<ImEventList> selectParam_page(Map param);

    List<ImEventList> selectEventList(String accid);

    int insertByBatch(List<ImEventList> list);
}