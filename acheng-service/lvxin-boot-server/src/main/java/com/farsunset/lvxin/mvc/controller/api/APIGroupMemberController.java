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

import com.farsunset.lvxin.cim.push.BroadcastMessagePusher;
import com.farsunset.lvxin.dto.AddMemberDTO;
import com.farsunset.lvxin.model.Group;
import com.farsunset.lvxin.model.GroupMember;
import com.farsunset.lvxin.model.Message;
import com.farsunset.lvxin.model.User;
import com.farsunset.lvxin.model.dto.BaseResult;
import com.farsunset.lvxin.model.vo.GroupMemberVO;
import com.farsunset.lvxin.mvc.annotation.TokenAccount;
import com.farsunset.lvxin.service.GroupMemberService;
import com.farsunset.lvxin.service.GroupService;
import com.farsunset.lvxin.service.UserService;
import com.farsunset.lvxin.util.Constants;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/group/member")
public class APIGroupMemberController {

    @Resource
    private GroupMemberService groupMemberService;

    @Resource
    private GroupService groupService;

    @Resource
    private UserService userService;

    @Resource
    BroadcastMessagePusher broadcastMessagePusher;

    @GetMapping(value = "/list/{id}")
    public BaseResult list(@PathVariable long id) {
        List<GroupMemberVO> vos = groupMemberService.getMemberList(id).stream()
                .map(member ->
                        GroupMemberVO.collect(member, userService.get(member.getAccount()))
                ).collect(Collectors.toList());
        return BaseResult.makeDataList(vos);
    }

    @PostMapping(value = "")
    public BaseResult add(GroupMember member) {

        if (groupService.queryById(member.getGroupId()) == null) {
            return BaseResult.make(HttpStatus.NOT_FOUND.value());
        } else {
            member.setHost(GroupMember.RULE_NORMAL);
            groupMemberService.add(member);
        }

        return BaseResult.make();
    }

    /**
     * 添加多个好友进群，最多一次拉15个
     *
     * @param dto
     * @return
     */
    @PostMapping(value = "/addMember", produces = MediaType.APPLICATION_JSON_VALUE)
    public BaseResult add(@RequestBody AddMemberDTO dto) {
        Group group = groupService.queryById(dto.getGroupId());
        if (null == group) {
            return BaseResult.make(HttpStatus.NOT_FOUND.value());
        } else {

            List<String> accounts = dto.getAccounts();
            if (CollectionUtils.isEmpty(accounts)) {
                return BaseResult.make(HttpStatus.BAD_REQUEST.value());
            }

            if (accounts.size() > 15) {
                return BaseResult.make(HttpStatus.BAD_REQUEST.value());
            }

            List<GroupMember> memberList = groupMemberService.getMemberList(dto.getGroupId());
            if (null != memberList && memberList.size() > 0 && accounts.size() > 0) {
                memberList.forEach(m -> {
                            accounts.remove(m.getAccount());
                        }
                );
            }

            if (CollectionUtils.isEmpty(accounts)) {
                return BaseResult.make(HttpStatus.BAD_REQUEST.value());
            }

            List<GroupMember> groupMembers = accounts.stream().map(s -> {
                GroupMember member = new GroupMember();
                member.setGroupId(dto.getGroupId());
                member.setAccount(s);
                member.setHost(GroupMember.RULE_NORMAL);
                member.setTimestamp(System.currentTimeMillis());
                return member;
            }).collect(Collectors.toList());

            groupMemberService.addMembers(groupMembers);

            broadcastMessage(accounts, String.format("收到邀请，加入群:%s", group.getName()));
        }

        return BaseResult.make();
    }


    @DeleteMapping(value = "/{groupId}")
    public BaseResult delete(@PathVariable Long groupId, @TokenAccount String account) {

        GroupMember member = new GroupMember();
        member.setGroupId(groupId);
        member.setAccount(account);
        groupMemberService.remove(member);

        return BaseResult.make();
    }

    @DeleteMapping(value = "/batch/{groupId}/{account}")
    public BaseResult getout(@PathVariable Long groupId, @PathVariable String account) {

        String[] accounts = account.split(",");
        List<String> list = new ArrayList<>(Arrays.asList(accounts));
        groupMemberService.remove(list, groupId);

        return BaseResult.make();
    }

//    @PostMapping(value = "/invite")
//    public BaseResult invite(String account, String content) {
//
//        String[] accounts = account.split(",");
//
//        broadcastMessage(Arrays.asList(accounts), content);
//
//        return BaseResult.make();
//    }

    private void broadcastMessage(final List<String> list, String content) {
        Message message = new Message();
        message.setAction(Constants.MessageAction.ACTION_105);
        message.setContent(content);
        message.setSender(Constants.SYSTEM);

        broadcastMessagePusher.push(message, list);

    }

}
