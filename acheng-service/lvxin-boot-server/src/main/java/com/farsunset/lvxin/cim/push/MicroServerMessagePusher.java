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

import com.farsunset.lvxin.model.Message;
import com.farsunset.lvxin.model.MicroServer;
import com.farsunset.lvxin.repository.MessageRepository;
import com.farsunset.lvxin.repository.SubscriberRepository;
import com.farsunset.lvxin.util.Constants;
import com.farsunset.lvxin.util.JSONUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * 公众号向所有订阅用户发消息
 */
@Component
public class MicroServerMessagePusher extends BaseMessagePusher {

    @Resource
    private SubscriberRepository subscriberRepository;

    @Resource
    private MessageRepository messageRepository;

    @Override
    @Async(value = "pushTaskExecutor")
    public void push(final Message message) {
        List<String> accountList = subscriberRepository.findAccountList(message.getReceiver());
        super.push(message, accountList);
    }

    @Async(value = "pushTaskExecutor")
    public void broadcastOnInfoUpdated(MicroServer microServer) {

        messageRepository.deleteBySenderAndAction(microServer.getAccount(), Constants.MessageAction.ACTION_203);
        Message message = new Message();
        message.setSender(microServer.getAccount());
        message.setAction(Constants.MessageAction.ACTION_203);
        message.setContent(JSONUtils.toJSONString(microServer));
        message.setReceiver(microServer.getAccount());

        push(message);

    }

    @Async(value = "pushTaskExecutor")
    public void broadcastOnLogoUpdated(String account) {

        messageRepository.deleteBySenderAndAction(account, Constants.MessageAction.ACTION_205);

        Message message = new Message();
        message.setSender(account);
        message.setAction(Constants.MessageAction.ACTION_205);
        message.setReceiver(account);
        push(message);
    }

    @Async(value = "pushTaskExecutor")
    public void broadcastOnDelete(String account) {

        Message message = new Message();
        message.setSender(account);
        message.setAction(Constants.MessageAction.ACTION_206);
        message.setReceiver(account);

        push(message);

        subscriberRepository.deleteByTarget(account);
    }
}
