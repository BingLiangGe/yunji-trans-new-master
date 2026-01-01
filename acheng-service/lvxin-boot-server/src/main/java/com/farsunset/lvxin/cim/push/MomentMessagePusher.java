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

import com.farsunset.lvxin.model.Comment;
import com.farsunset.lvxin.model.Message;
import com.farsunset.lvxin.model.Moment;
import com.farsunset.lvxin.repository.MessageRepository;
import com.farsunset.lvxin.service.MomentRuleService;
import com.farsunset.lvxin.util.Constants;
import com.farsunset.lvxin.util.JSONUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * 推送圈子消息 过滤屏蔽我的人以及被我屏蔽的人
 */
@Component
public class MomentMessagePusher extends BaseMessagePusher {

    @Resource
    private MomentRuleService momentRuleService;

    @Resource
    private MessageRepository messageRepository;

    @Resource
    private DefaultMessagePusher defaultMessagePusher;

    @Override
    @Async(value = "pushTaskExecutor")
    public void push(Message message) {
        List<String> accountList = momentRuleService.queryFilteredList(message.getSender());
        super.push(message, accountList);
    }

    @Async(value = "pushTaskExecutor")
    public void notifyPublishEvent(Moment moment) {
        Message message = new Message();
        message.setAction(Constants.MessageAction.ACTION_500);
        message.setSender(moment.getAccount());
        message.setContent(String.valueOf(moment.getId()));
        push(message);

    }

    @Async(value = "pushTaskExecutor")
    public void notifyDeleteEvent(Moment moment) {
        Message message = new Message();
        message.setAction(Constants.MessageAction.ACTION_503);
        message.setContent(String.valueOf(moment.getId()));
        message.setSender(moment.getAccount());
        push(message);

		/*
		 删除掉广播出去的该条内容发布的消息
		 */
        messageRepository.deleteBySenderAndAction(moment.getAccount(), Constants.MessageAction.ACTION_500);
    }


    /**
     * 评论被删除或者被取消点赞，只通知文章作者
     */
    @Async(value = "pushTaskExecutor")
    public void notifyDeleteComment(String authorAccount, Comment comment) {
        /*
         * 如果自己在自己的文章里删除评论或者取消点赞 则不发通知
         */
        if (Objects.equals(comment.getAccount(), authorAccount)) {
            return;
        }

        Message message = new Message();
        message.setSender(comment.getAccount());
        message.setContent(String.valueOf(comment.getId()));
        message.setAction(Constants.MessageAction.ACTION_504);
        message.setReceiver(authorAccount);
        defaultMessagePusher.push(message);
    }

    /**
     * 有新的赞时，发送提醒消息文章发布者
     */
    @Async(value = "pushTaskExecutor")
    public void notifyPraiseMessage(String authorAccount, Comment comment) {

        /*
        如果自己给自己点赞 则不发通知
        */
        if (Objects.equals(comment.getAccount(), authorAccount)) {
            return;
        }

        Message praiseMessage = new Message();
        praiseMessage.setSender(comment.getAccount());
        praiseMessage.setContent(JSONUtils.toJSONString(comment));
        praiseMessage.setAction(Constants.MessageAction.ACTION_501);
        praiseMessage.setReceiver(authorAccount);
        praiseMessage.setExtra(String.valueOf(comment.getId()));
        defaultMessagePusher.push(praiseMessage);

    }

    /**
     * 有新的评论时，发送提醒消息给 被回复者
     */
    @Async(value = "pushTaskExecutor")
    public void notifyCommentMessage(String authorAccount, Comment comment) {
        Message commentMessage = new Message();
        commentMessage.setSender(comment.getAccount());
        commentMessage.setContent(JSONUtils.toJSONString(comment));
        // 记录下该条评论的ID，用于后续通过评论ID删除这个提醒
        commentMessage.setExtra(String.valueOf(comment.getId()));

        // 如果别人回复自己的文章，或者别人在你文章里评论别人的评论，则发送消息给文章作者
        boolean isAnswerNotAuthor = !comment.getAccount().equals(authorAccount);
        if (isAnswerNotAuthor) {
            commentMessage.setAction(Constants.MessageAction.ACTION_501);
            commentMessage.setReceiver(authorAccount);
            defaultMessagePusher.push(commentMessage);
        }

        // 被回复者是不是文章的作者
        boolean isReplyNotAuthor = !authorAccount.equals(comment.getReply());
        // 是不是回复别人的评论
        boolean isReplyComment = comment.getType().equals(Comment.ACTION_1);

        if (isReplyComment && isReplyNotAuthor) {
            commentMessage.setReceiver(comment.getReply());
            commentMessage.setAction(Constants.MessageAction.ACTION_502);
            defaultMessagePusher.push(commentMessage);
        }

    }

}
