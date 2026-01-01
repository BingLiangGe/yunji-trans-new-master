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
import com.farsunset.lvxin.repository.UserRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * 推送批量用户消息
 */
@Component
public class BroadcastMessagePusher extends BaseMessagePusher {


    @Resource
    private UserRepository userRepository;


    /**
     * 推送全部用户
     */
    @Override
    @Async(value = "pushTaskExecutor")
    public void push(Message message) {
        List<String> accounts = userRepository.findAccountList();
        super.push(message, accounts);
    }


    /**
     * 推送全部在线的用户
     */
    @Async(value = "pushTaskExecutor")
    public void pushOnline(Message message) {
        List<String> accountList = cimSessionService.getOnlineAccountList();
        super.push(message, accountList);
    }
}
