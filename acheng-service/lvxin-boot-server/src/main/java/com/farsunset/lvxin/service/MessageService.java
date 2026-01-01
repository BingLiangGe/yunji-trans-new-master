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
package com.farsunset.lvxin.service;

import com.farsunset.lvxin.model.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface MessageService {

    /**
     * 保存通知信息
     *
     * @param message
     */
    void save(Message message);

    /**
     * 修改通知信息
     *
     * @param message
     */
    void update(Message message);

    /**
     * 修改通知信息状态
     *
     * @param id
     */
    void updateState(Long id, String status);

    /**
     * 删除通知
     *
     * @param id
     */
    void delete(Long id);

    /**
     * 删除通知
     *
     * @param sender
     */
    void deleteBySenderAndAction(String sender, String action);


    /**
     * 删除评论 点赞相关通知
     *
     * @param commentId 评论的ID 存与extra字段
     */
    void deleteCommentRemind(String sender, String receiver, long commentId);

    /**
     * 查看通知
     *
     * @param id
     * @return MessageMO
     */
    Message queryById(Long id);

    /**
     * 查询用户未正常接收的通知
     *
     * @param receiver
     * @return List<Message>
     */
    List<Message> queryOffLineMessages(String receiver);

    /**
     * 批量删除
     */
    void deleteObsoleted();

    Page<Message> queryPage(Message mo, Pageable pageable);

    Page<Message> queryChatPage(String selfAccount, String targetAccount, Pageable pageable);

    void updateBatchReceived(String account);

    /**
     * 根据消息id标记消息全部已读
     *
     * @param messageIds
     * @param account
     */
    void batchReceiveByIds(List<String> messageIds, String account);

    /**
     * 标记指定的好友消息全部已读
     *
     * @param account
     * @param friend
     */
    void batchReceiveByUser(String account, String friend);

    /**
     * 标记指定群组消息为已读
     *
     * @param account
     * @param groupId
     */
    void batchReceiveByGroup(String account, String groupId);

    /**
     * 清除2个人的聊天记录
     *
     * @param sender
     * @param receiver
     */
    void clear(String sender, String receiver);

    /**
     * 删除通知
     *
     * @param id
     */
    void revoke(Long id);

    /**
     *
     */
    void clear(String account);
}
