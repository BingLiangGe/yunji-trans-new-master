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
package com.farsunset.lvxin.mvc.controller.api;

import com.farsunset.lvxin.cim.push.DefaultMessagePusher;
import com.farsunset.lvxin.cim.push.MessagePusherProxy;
import com.farsunset.lvxin.dto.BatchMessageIdDTO;
import com.farsunset.lvxin.model.Message;
import com.farsunset.lvxin.model.dto.BaseResult;
import com.farsunset.lvxin.model.dto.MessageResult;
import com.farsunset.lvxin.model.message.bean.Receiver;
import com.farsunset.lvxin.mvc.annotation.TokenAccount;
import com.farsunset.lvxin.service.MessageService;
import com.farsunset.lvxin.util.Constants;
import com.farsunset.lvxin.util.JSONUtils;
import com.farsunset.lvxin.util.MessageUtils;
import com.farsunset.lvxin.util.PageCompat;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/message")
public class APIMessageController {

    @Resource
    private MessagePusherProxy messagePusherProxy;

    @Resource
    private MessageService messageService;

    @Resource
    private DefaultMessagePusher defaultMessagePusher;

    /**
     * 此方法仅仅在集群时，通过服务器调用
     */
    @PostMapping(value = "/dispatch", produces = "application/json")
    public MessageResult dispatch(@RequestBody Message message) {
        return send(message);
    }

    @PostMapping(value = "/send")
    public MessageResult send(Message message) {

        MessageResult result = new MessageResult();

        messagePusherProxy.push(message);

        result.id = message.getId();
        result.timestamp = message.getTimestamp();

        return result;
    }

    @GetMapping(value = "/read/{id}")
    public BaseResult read(@PathVariable Long id) {

        messageService.updateState(id, Message.STATE_READ);

        return BaseResult.make();
    }

    @GetMapping(value = "/read/{id}/{receiver}")
    public BaseResult readNotify(@PathVariable Long id, @PathVariable String receiver) {


        messageService.updateState(id, Message.STATE_READ);

        Message message = new Message();
        message.setSender(Constants.SYSTEM);
        message.setContent(String.valueOf(id));
        message.setReceiver(receiver);
        message.setAction(Constants.MessageAction.ACTION_108);
        defaultMessagePusher.push(message);

        return BaseResult.make();
    }

    @GetMapping(value = "/received/{id}")
    public BaseResult received(@PathVariable Long id) {
        messageService.updateState(id, Message.STATE_RECEIVED);

        return BaseResult.make();
    }

    @DeleteMapping(value = "/{id}")
    public BaseResult delete(@PathVariable Long id) {

        messageService.delete(id);

        return BaseResult.make();
    }

    @GetMapping(value = "/list/{targetAccount}/{currentPage}")
    public BaseResult list(@TokenAccount String account, @PathVariable String targetAccount, @PathVariable int currentPage) {

        Pageable pageable = PageRequest.of(currentPage, Constants.API_PAGE_SIZE);
        Page<Message> page = messageService.queryChatPage(account, targetAccount, pageable);
        return PageCompat.transform(page);
    }

    @GetMapping(value = "/list/offline")
    public BaseResult offlineList(@TokenAccount String account) {
        return BaseResult.makeDataList(messageService.queryOffLineMessages(account));
    }

    @GetMapping(value = "/received/batch")
    public BaseResult batchReceive(@TokenAccount String account) {
        messageService.updateBatchReceived(account);
        return BaseResult.make();
    }

    @GetMapping(value = "/received/batchReceiveByUser")
    public BaseResult batchReceiveByUser(@TokenAccount String account, String friend) {
        messageService.batchReceiveByUser(account, friend);
        return BaseResult.make();
    }

    @GetMapping(value = "/received/batchReceiveByGroup")
    public BaseResult batchReceiveByGroup(@TokenAccount String account, String groupId) {
        messageService.batchReceiveByGroup(account, groupId);
        return BaseResult.make();
    }

    @PostMapping(value = "/received/batch")
    public BaseResult batchReceiveByIds(@RequestBody BatchMessageIdDTO batchMessageIdDTO, @TokenAccount String account) {
        if (CollectionUtils.isEmpty(batchMessageIdDTO.getIds())) {
            BaseResult result = BaseResult.make(HttpStatus.BAD_REQUEST.value());
            result.setMessage("批量清除未读消息失败，消息关键信息缺失！");
            return result;
        }
        messageService.batchReceiveByIds(batchMessageIdDTO.getIds(), account);
        return BaseResult.make();
    }

    @PostMapping(value = "/forward")
    public BaseResult forward(Message model) {
        List<Receiver> receiverList = JSONUtils.parseList(model.getReceiver(), Receiver.class);
        List<Long> idList = new ArrayList<>(receiverList.size());
        for (Receiver receiver : receiverList) {

            Message message = MessageUtils.clone(model);
            message.setReceiver(receiver.id);
            message.setAction(receiver.type);

            messagePusherProxy.push(message);

            idList.add(message.getId());
        }
        return BaseResult.makeDataList(idList);
    }

    @DeleteMapping(value = "/revoke/{id}")
    public BaseResult revoke(@PathVariable Long id) {

        messageService.revoke(id);

        return BaseResult.make();
    }

    @DeleteMapping(value = "/chatting/clear")
    public BaseResult clearChatting(@TokenAccount String account, String receiver) {

        messageService.clear(account, receiver);

        return BaseResult.make();
    }

    @DeleteMapping(value = "/clear/all")
    public BaseResult clearAll(@TokenAccount String account) {

        messageService.clear(account);

        return BaseResult.make();
    }
}
