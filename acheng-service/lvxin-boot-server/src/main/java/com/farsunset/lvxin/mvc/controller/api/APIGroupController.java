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

import com.farsunset.lvxin.model.Group;
import com.farsunset.lvxin.model.User;
import com.farsunset.lvxin.model.dto.BaseResult;
import com.farsunset.lvxin.model.vo.GroupMemberVO;
import com.farsunset.lvxin.model.vo.GroupsVO;
import com.farsunset.lvxin.mvc.annotation.TokenAccount;
import com.farsunset.lvxin.service.GroupService;
import com.farsunset.lvxin.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/group")
@Slf4j
public class APIGroupController {

    @Resource
    private GroupService groupService;

    @Resource
    private UserService userService;

    @GetMapping(value = "/list/me")
    public BaseResult list(@TokenAccount String account) {
        List<Group> relevantList = groupService.getRelevantList(account);
        List<GroupsVO> groups = relevantList.stream().map(group -> {
            GroupsVO groupsVO = new GroupsVO();
            groupsVO.setId(group.getId());
            groupsVO.setCategory(group.getCategory());
            groupsVO.setFounder(group.getFounder());
            groupsVO.setName(group.getName());
            groupsVO.setTimestamp(group.getTimestamp());
            groupsVO.setSummary(group.getSummary());
            List<GroupMemberVO> vos = group.getMemberList().stream()
                    .map(member ->
                            GroupMemberVO.collect(member, userService.get(member.getAccount()))
                    ).collect(Collectors.toList());
            groupsVO.setMemberList(vos);
            return groupsVO;
        }).collect(Collectors.toList());
        return BaseResult.makeDataList(groups);
    }

    @GetMapping(value = "/list")
    public BaseResult look() {

        return BaseResult.makeDataList(groupService.queryAll());
    }

    @GetMapping(value = "/{id}")
    public BaseResult detailed(@PathVariable long id) {

        return BaseResult.makeData(groupService.queryById(id));
    }

    @GetMapping(value = "/search/{keyword}")
    public BaseResult search(@PathVariable String keyword) {

        return BaseResult.makeData(groupService.queryByKeyword(keyword));
    }

    @PostMapping(value = "")
    public BaseResult create(Group group, @TokenAccount String founder) {

        group.setFounder(founder);
        groupService.add(group);

        return BaseResult.makeData(group);
    }

    @PatchMapping(value = "/name")
    public BaseResult setName(long id, String name) {
        try {
            groupService.updateName(id, name);
        } catch (Exception e) {
            log.info("修改群名称失败：", e);
            return BaseResult.make(HttpStatus.BAD_REQUEST.value());
        }

        return BaseResult.make();
    }


    @PatchMapping(value = "/summary")
    public BaseResult setSummary(long id, String summary) {

        groupService.updateSummary(id, summary);

        return BaseResult.make();
    }


    @PatchMapping(value = "/logo")
    public BaseResult setLogo(long id) {

        groupService.updateLogo(id);

        return BaseResult.make();
    }

    @DeleteMapping(value = "/{id}")
    public BaseResult disband(@PathVariable long id) {
        groupService.delete(id);
        return BaseResult.make();
    }

}
