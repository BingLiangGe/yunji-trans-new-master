package com.yunji.service;

import com.alibaba.fastjson.JSONObject;
import com.yunji.dto.*;
import com.yunji.vo.ImCommonVo;
import com.yunji.vo.ImRegVo;
import com.yunji.vo.ImUserCardVo;

/**
 * im服务注册
 */
public interface IMService {

    /**
     * 指定id创建简单的用户
     *
     * @param id
     * @return
     */
    ImRegVo registerImUser(String id);

    /**
     * 创建指定属性的用户
     *
     * @param vo
     * @return
     */
    ImRegVo registerImUser(ImUserDto vo);

    //网易云信token更新
    ImCommonVo updateImUserToken(ImUserTokenUpdateDto dto);

    //重置网易云通信token
    ImRegVo resetImUserToken(String accid);

    //封禁网易云通信ID
    ImCommonVo blockUser(ImUserBlockDto dto);

    //解禁网易云通信ID
    ImCommonVo unblockUser(String accid);

    //更新用户名片
    ImCommonVo updateUserCard(ImUserDto dto);

    //获取用户名片
    ImUserCardVo getUserCard(String accids);

    //推送普通消息
    boolean sendMessage(ImSendMessageDto request);

    //推送自定义系统消息
    boolean sendAttachMessage(ImSendAttachMessageDto request);

}
