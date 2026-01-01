package com.yunji.service;

import com.yunji.dto.SetupBannedMessageDto;
import com.yunji.dto.SetupDonnopDto;
import com.yunji.dto.SetupMuteAvDto;
import com.yunji.vo.ImCommonVo;

/**
 * 设置禁言
 */
public interface IMSetUpService {


    ImCommonVo setDonnop(SetupDonnopDto dto);//设置桌面端在线时移动端是否需要推送

    ImCommonVo setMute(SetupBannedMessageDto dto);    //账号全局禁言

    ImCommonVo setMuteAv(SetupMuteAvDto dto);    //账号全局禁用音视频

}
