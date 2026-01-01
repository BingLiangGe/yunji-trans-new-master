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
import com.farsunset.lvxin.model.Group;
import com.farsunset.lvxin.model.GroupMember;
import com.farsunset.lvxin.model.Message;
import com.farsunset.lvxin.model.User;
import com.farsunset.lvxin.model.message.content.ContentAction104;
import com.farsunset.lvxin.repository.GroupRepository;
import com.farsunset.lvxin.repository.MessageRepository;
import com.farsunset.lvxin.repository.specification.GroupSpecification;
import com.farsunset.lvxin.service.GroupMemberService;
import com.farsunset.lvxin.service.GroupService;
import com.farsunset.lvxin.template.GroupRedisTemplate;
import com.farsunset.lvxin.util.Constants;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.transaction.Transactional;
import java.util.List;
import java.util.Objects;

@Service
public class GroupServiceImpl implements GroupService {

    @Resource
    private GroupRepository groupRepository;

    @Resource
    private GroupMemberService groupMemberService;

    @Resource
    private GroupMessagePusher groupMessagePusher;

    @Resource
    private MessageRepository messageRepository;

    @Resource
    private GroupRedisTemplate groupRedisTemplate;


    @Override
    public void add(Group group) {

        group.setTimestamp(System.currentTimeMillis());
        groupRepository.save(group);

        GroupMember member = new GroupMember();
        member.setAccount(group.getFounder());
        member.setGroupId(group.getId());
        member.setHost(GroupMember.RULE_FOUNDER);

        groupMemberService.save(member);

        groupRedisTemplate.save(group);
    }

    @Override
    public List<Group> getRelevantList(String account) {
        List<Group> list = groupRepository.getRelevantList(account);
        for (Group group : list) {
            group.setMemberList(groupMemberService.getMemberList(group.getId()));
        }
        return list;
    }

    @Override
    public Group queryById(long id) {

        Group group = groupRedisTemplate.get(id);

        if (group == null) {
            group = groupRepository.findById(id).orElse(null);
            groupRedisTemplate.saveOrRemove(id, group);
        }

        return group;
    }


    @Override
    public void delete(long id) {
        Group group = queryById(id);
        groupRepository.delete(group);

        messageRepository.deleteGroupMessage(String.valueOf(id));

        List<String> accountList = groupMemberService.getMemberAccountList(id);
        accountList.remove(group.getFounder());

        Message message = new Message();
        message.setSender(Constants.SYSTEM);
        message.setAction(Constants.MessageAction.ACTION_104);
        message.setContent(new ContentAction104(id, group.getName()).toString());

        groupMessagePusher.pushEvent(message, accountList);

        groupRedisTemplate.remove(id);
        groupMemberService.remove(id);
    }

    @Override
    public Page<Group> queryPage(Group group, Pageable pageable) {
        return groupRepository.findAll(GroupSpecification.of(group), pageable);
    }

    @Override
    public List<Group> queryAll() {
        return groupRepository.findAll();
    }

    @Override
    public User queryFounder(long id) {
        return groupRepository.queryFounder(id);
    }

    @Override
    public Group queryByKeyword(String keyword) {
        Group group;
        if (StringUtils.isNumeric(keyword)) {
            group = groupRepository.findById(Long.parseLong(keyword)).orElse(null);
        } else {
            group = groupRepository.findFirstByName(keyword);
        }
        if (group != null) {
            group.setMemberList(groupMemberService.getMemberList(group.getId()));
        }
        return group;
    }


    @Transactional(rollbackOn = Exception.class)
    @Override
    public void updateName(long id, String name) throws Exception {
        Group group = queryById(id);
        if (group == null || Objects.equals(group.getName(), name)) {
            return;
        }
        if (1 == groupRepository.updateGroupNameById(id, name)) {

            group.setName(name);

            groupRedisTemplate.save(group);

            messageRepository.deleteBySenderAndAction(String.valueOf(id), Constants.MessageAction.ACTION_114);

            Message message = new Message();
            message.setSender(String.valueOf(id));
            message.setAction(Constants.MessageAction.ACTION_114);
            message.setContent(name);

            groupMessagePusher.pushEvent(message);
        } else {
            throw new Exception("修改群名称失败！");
        }
    }


    @Override
    public void updateSummary(long id, String summary) {
        Group group = queryById(id);
        if (group == null || Objects.equals(group.getSummary(), summary)) {
            return;
        }

        group.setSummary(summary);
        groupRepository.saveAndFlush(group);
        groupRedisTemplate.save(group);

        messageRepository.deleteBySenderAndAction(String.valueOf(id), Constants.MessageAction.ACTION_115);

        Message message = new Message();
        message.setSender(String.valueOf(id));
        message.setAction(Constants.MessageAction.ACTION_115);
        message.setContent(summary);

        groupMessagePusher.pushEvent(message);

    }

    @Override
    public void updateLogo(long id) {

        messageRepository.deleteBySenderAndAction(String.valueOf(id), Constants.MessageAction.ACTION_116);

        Message message = new Message();
        message.setSender(String.valueOf(id));
        message.setAction(Constants.MessageAction.ACTION_116);
        groupMessagePusher.pushEvent(message);
    }

    @Override
    public void delete(String account) {
        List<Long> groupIdList = groupRepository.findIdList(account);
        groupIdList.forEach(this::delete);
        groupMemberService.delete(account);
    }

}
