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
package com.farsunset.lvxin.service.impl;

import com.farsunset.lvxin.cim.push.DefaultMessagePusher;
import com.farsunset.lvxin.model.Message;
import com.farsunset.lvxin.model.message.bean.*;
import com.farsunset.lvxin.repository.MessageRepository;
import com.farsunset.lvxin.repository.specification.MessageSpecification;
import com.farsunset.lvxin.service.FileManagerService;
import com.farsunset.lvxin.service.IDGenerateService;
import com.farsunset.lvxin.service.MessageService;
import com.farsunset.lvxin.util.Constants;
import com.farsunset.lvxin.util.JSONUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.List;

@Service
public class MessageServiceImpl implements MessageService {

    @Resource
    private MessageRepository messageRepository;

    @Resource
    private FileManagerService fileManagerServiceProxy;

    @Resource
    private IDGenerateService snowflakeService;

    @Resource
    private DefaultMessagePusher defaultMessagePusher;


    @Override
    public void delete(Long id) {
        Message msg = queryById(id);
        if (msg != null) {
            messageRepository.delete(msg);
            deleteFile(msg);
        }
    }

    @Override
    public Message queryById(Long id) {
        return messageRepository.findById(id).orElse(null);
    }


    @Override
    public List<Message> queryOffLineMessages(String receiver) {

        Message condition = new Message();
        condition.setReceiver(receiver);
        condition.setFormat(null);
        condition.setState(Message.STATE_NOT_RECEIVED);

        return messageRepository.findAll(MessageSpecification.of(condition), Sort.by(Sort.Order.asc("timestamp")));
    }

    @Override
    public void save(Message message) {
        // 9开头的为无需记录的动作消息
        if (message.isActionMessage()) {
            return;
        }

        if (message.getId() == null) {
            message.setId(snowflakeService.getLongId());
        }

        if (message.getState() == null) {
            message.setState(Message.STATE_NOT_RECEIVED);
        }

        message.setTimestamp(System.currentTimeMillis());

        messageRepository.save(message);
    }

    @Override
    public void update(Message obj) {
        messageRepository.saveAndFlush(obj);
    }

    @Override
    public void updateState(Long id, String status) {
        messageRepository.updateState(id, status);
    }

    @Override
    public void deleteObsoleted() {
        messageRepository.deleteObsoleted();
    }

    @Override
    public Page<Message> queryPage(Message model, Pageable pageable) {
        return this.messageRepository.findAll(MessageSpecification.of(model), pageable);
    }

    @Override
    public Page<Message> queryChatPage(String selfAccount, String targetAccount, Pageable pageable) {
        Specification<Message> specification = new Specification<Message>() {

            private static final long serialVersionUID = 1L;

            @Override
            public Predicate toPredicate(Root<Message> root, CriteriaQuery<?> query, CriteriaBuilder builder) {

                List<Predicate> predicatesList = new ArrayList<>();

                Predicate selfSend = builder.and(builder.equal(root.get("sender").as(String.class), selfAccount), builder.equal(root.get("receiver").as(String.class), targetAccount));
                Predicate selfRec = builder.and(builder.equal(root.get("sender").as(String.class), targetAccount), builder.equal(root.get("receiver").as(String.class), selfAccount));

                predicatesList.add(builder.and(builder.or(selfSend, selfRec)));

                predicatesList.add(builder.equal(root.get("action").as(String.class), Constants.MessageAction.ACTION_0));

                query.where(predicatesList.toArray(new Predicate[0]));
                query.orderBy(builder.desc(root.get("timestamp").as(Long.class)));
                return query.getRestriction();
            }
        };

        return this.messageRepository.findAll(specification, pageable);
    }


    @Override
    public void deleteBySenderAndAction(String sender, String type) {
        messageRepository.deleteBySenderAndAction(sender, type);
    }

    @Override
    public void updateBatchReceived(String account) {
        messageRepository.updateBatchReceived(account);
    }

    @Override
    public void batchReceiveByIds(List<String> messageIds, String account) {
        messageRepository.batchReceiveByIds(messageIds, account);
    }

    @Override
    public void batchReceiveByUser(String account, String friend) {
        messageRepository.batchReceiveByUser(account, friend);
    }

    @Override
    public void batchReceiveByGroup(String account, String groupId) {
        messageRepository.batchReceiveByGroup(account, groupId);
    }

    @Override
    public void clear(String sender, String receiver) {
        messageRepository.deleteUserMessage(sender, receiver);

        Message message = new Message();
        message.setSender(sender);
        message.setAction(Constants.MessageAction.ACTION_403);
        message.setReceiver(receiver);

        defaultMessagePusher.push(message);
    }

    @Override
    public void revoke(Long id) {
        Message target = queryById(id);
        if (target == null) {
            return;
        }

        delete(id);

        if (target.getState().equals(Message.STATE_NOT_RECEIVED)) {
            return;
        }
        /*
         * 单聊给对方用户发送撤回消息事件
         */
        Message message = new Message();
        message.setAction(Constants.MessageAction.ACTION_101);
        message.setSender(target.getSender());
        message.setReceiver(target.getReceiver());
        message.setContent(id.toString());

        defaultMessagePusher.push(message);
    }

    @Override
    public void clear(String account) {
        List<String> actionList = new ArrayList<>();
        actionList.add(Constants.MessageAction.ACTION_0);
        actionList.add(Constants.MessageAction.ACTION_1);
        actionList.add(Constants.MessageAction.ACTION_2);
        actionList.add(Constants.MessageAction.ACTION_3);
        messageRepository.clearAll(account, actionList);
    }

    private void deleteFile(Message message) {
        if (Constants.MessageFormat.FORMAT_FILE.equals(message.getFormat())) {
            ChatFile chatFile = JSONUtils.fromJson(message.getContent(), ChatFile.class);
            fileManagerServiceProxy.delete(Constants.Bucket.CHAT_SPACE, chatFile.file);
        }
        if (Constants.MessageFormat.FORMAT_MAP.equals(message.getFormat())) {
            ChatMap chatMap = JSONUtils.fromJson(message.getContent(), ChatMap.class);
            fileManagerServiceProxy.delete(Constants.Bucket.CHAT_SPACE, chatMap.image);
        }
        if (Constants.MessageFormat.FORMAT_VOICE.equals(message.getFormat())) {
            ChatVoice chatVoice = JSONUtils.fromJson(message.getContent(), ChatVoice.class);
            fileManagerServiceProxy.delete(Constants.Bucket.CHAT_SPACE, chatVoice.file);
        }
        if (Constants.MessageFormat.FORMAT_IMAGE.equals(message.getFormat())) {
            SNSImage image = JSONUtils.fromJson(message.getContent(), SNSImage.class);
            fileManagerServiceProxy.delete(Constants.Bucket.CHAT_SPACE, image.image);
            fileManagerServiceProxy.delete(Constants.Bucket.CHAT_SPACE, image.thumb);
        }
        if (Constants.MessageFormat.FORMAT_VIDEO.equals(message.getFormat())) {
            SNSVideo video = JSONUtils.fromJson(message.getContent(), SNSVideo.class);
            fileManagerServiceProxy.delete(Constants.Bucket.CHAT_SPACE, video.video);
            fileManagerServiceProxy.delete(Constants.Bucket.CHAT_SPACE, video.image);
        }
    }

    @Override
    public void deleteCommentRemind(String sender, String receiver, long commentId) {
        messageRepository.deleteCommentRemind(sender, receiver, String.valueOf(commentId));
    }
}
