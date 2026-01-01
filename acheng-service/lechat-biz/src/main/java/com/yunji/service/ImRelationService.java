package com.yunji.service;

import com.yunji.dto.ImUserGetRelationDto;
import com.yunji.dto.RelationAddDto;
import com.yunji.dto.RelationDeleteDto;
import com.yunji.dto.RelationSelectBlackListDto;
import com.yunji.dto.RelationSetBlackListDto;
import com.yunji.dto.RelationUpdateFriendInfoDto;
import com.yunji.vo.ImBlackMuteListVo;
import com.yunji.vo.ImCommonVo;
import com.yunji.vo.ImFriendListVo;

/**
 * 关系服务，好友
 */
public interface ImRelationService {


    ImCommonVo addFriend(RelationAddDto dto);//加好友

    ImCommonVo updateFriendInfo(RelationUpdateFriendInfoDto dto);//更新好友相关信息

    ImCommonVo removeFriend(RelationDeleteDto dto);    //删除好友

    ImFriendListVo getFriendRelation(ImUserGetRelationDto dto);    //获取好友关系

    ImCommonVo setSpecialRelation(RelationSetBlackListDto dto);    //设置黑名单/静音

    ImBlackMuteListVo listBlackAndMuteList(RelationSelectBlackListDto dto);//查看指定用户的黑名单和静音列表
}
