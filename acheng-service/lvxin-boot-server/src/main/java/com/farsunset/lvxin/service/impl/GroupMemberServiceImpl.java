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

import com.farsunset.lvxin.cim.push.GroupMessagePusher;
import com.farsunset.lvxin.model.GroupMember;
import com.farsunset.lvxin.model.Message;
import com.farsunset.lvxin.model.User;
import com.farsunset.lvxin.model.message.content.ContentAction107;
import com.farsunset.lvxin.model.message.content.ContentAction112;
import com.farsunset.lvxin.model.message.content.ContentAction113;
import com.farsunset.lvxin.repository.GroupMemberRepository;
import com.farsunset.lvxin.repository.GroupRepository;
import com.farsunset.lvxin.repository.MessageRepository;
import com.farsunset.lvxin.repository.UserRepository;
import com.farsunset.lvxin.service.GroupMemberService;
import com.farsunset.lvxin.util.Constants;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class GroupMemberServiceImpl implements GroupMemberService {

    @Resource
    private GroupMemberRepository groupMemberRepository;

    @Resource
    private MessageRepository messageRepository;

    @Resource
    private GroupMessagePusher groupMessagePusher;

    @Resource
    private GroupRepository groupRepository;

    @Resource
    private UserRepository userRepository;

    @Override
    public List<GroupMember> getMemberList(Long id) {
        return groupMemberRepository.queryMemberList(id);
    }

    @Override
    public List<User> getUserList(Long id) {
        return groupMemberRepository.findUserList(id);
    }


    @Override
    public void add(GroupMember member) {

        if (groupMemberRepository.exists(member.getGroupId(), member.getAccount())) {
            return;
        }

        member.setTimestamp(System.currentTimeMillis());
        groupMemberRepository.save(member);

        String userName = userRepository.findName(member.getAccount());
        String groupName = groupRepository.findName(member.getGroupId());

        Message message = new Message();
        message.setSender(member.getGroupId().toString());
        message.setAction(Constants.MessageAction.ACTION_113);
        message.setContent(new ContentAction113(member.getAccount(), member.getGroupId(), groupName).toString());

        groupMessagePusher.pushEvent(message);

    }

    @Override
    public void addMembers(List<GroupMember> groupMembers) {
        groupMemberRepository.saveAll(groupMembers);

        Long groupId = groupMembers.get(0).getGroupId();

        String groupName = groupRepository.findName(groupId);

        Message message = new Message();
        message.setSender(groupId.toString());
        message.setAction(Constants.MessageAction.ACTION_113);
        message.setContent(new ContentAction113(groupMembers.stream().map(GroupMember::getAccount).collect(Collectors.toList()), groupId, groupName).toString());

        groupMessagePusher.pushEvent(message);
    }

    @Override
    public void save(GroupMember member) {
        member.setTimestamp(System.currentTimeMillis());
        groupMemberRepository.save(member);
    }

    @Override
    public void remove(Long groupId) {
        groupMemberRepository.clean(groupId);
    }

    @Override
    public void remove(GroupMember member) {
        String account = member.getAccount();
        Long groupId = member.getGroupId();

        groupMemberRepository.remove(groupId, account);
        messageRepository.deleteGroupMessage(account, groupId.toString());

        String userName = userRepository.findName(account);
        String groupName = groupRepository.findName(groupId);

        Message message = new Message();
        message.setSender(groupId.toString());
        message.setAction(Constants.MessageAction.ACTION_112);
        message.setContent(new ContentAction112(account, userName, groupId, groupName).toString());

        groupMessagePusher.pushEvent(message);

    }

    @Override
    public List<String> getMemberAccountList(Long id) {
        return groupMemberRepository.getAccountList(id);
    }


    @Override
    public void remove(List<String> list, Long id) {

        // 删除和他们相关的消息
        messageRepository.deleteGroupMessage(list, String.valueOf(id));


        String groupName = groupRepository.findName(id);


        Message message = new Message();
        message.setAction(Constants.MessageAction.ACTION_107);
        message.setSender(id.toString());
        message.setContent(new ContentAction107(id, groupName, list).toString());

        List<String> accountList = getMemberAccountList(id);

        groupMessagePusher.pushEvent(message, accountList);

        groupMemberRepository.remove(id, list);
    }

    @Override
    public void delete(String account) {
        List<GroupMember> memberList = groupMemberRepository.findList(account);
        memberList.forEach(this::remove);
    }
}
