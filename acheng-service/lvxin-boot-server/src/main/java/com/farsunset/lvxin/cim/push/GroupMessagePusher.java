/*
 * Copyright 2013-2019 Xia Jun(3979434@qq.com).
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 ***************************************************************************************
 *                                                                                     *
 *                        Website : http://www.farsunset.com                           *
 *                                                                                     *
 ***************************************************************************************
 */
package com.farsunset.lvxin.cim.push;

import acheng1314.cn.util.StringUtils;
import com.farsunset.lvxin.model.Message;
import com.farsunset.lvxin.repository.GroupMemberRepository;
import com.farsunset.lvxin.util.Constants;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * 推送群消息
 */
@Component
public class GroupMessagePusher extends BaseMessagePusher {

    @Resource
    private GroupMemberRepository groupMemberRepository;

    @Override
    public void preHandle(Message message) {
        message.setState(Message.STATE_RECEIVED);
        messageService.save(message);
    }

    @Override
    @Async(value = "pushTaskExecutor")
    public void push(final Message message) {

        String sender = message.getSender();
        String groupId = message.getReceiver();

        //原消息带扩展字段，默认携带，否则为用户标志
        message.setExtra(!StringUtils.isEmpty(message.getExtra()) ? message.getExtra() : sender);
        message.setAction(Constants.MessageAction.ACTION_3);
        message.setSender(groupId);

        List<String> accountList = groupMemberRepository.getAccountList(Long.valueOf(groupId));
        accountList.remove(sender);

        super.push(message, accountList);
    }

    /*
     * 推送事件类广播消息给所有群成员
     */
    @Async(value = "pushTaskExecutor")
    public void pushEvent(final Message msg) {
        List<String> accountList = groupMemberRepository.getAccountList(Long.valueOf(msg.getSender()));
        super.push(msg, accountList);

    }

    /*
     * 推送事件类广播消息给指定的群成员
     */
    @Async(value = "pushTaskExecutor")
    public void pushEvent(final Message msg, final List<String> accountList) {
        super.push(msg, accountList);
    }

}
