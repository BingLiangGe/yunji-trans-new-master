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
package com.farsunset.lvxin.mvc.controller.web;

import com.farsunset.lvxin.model.Group;
import com.farsunset.lvxin.model.User;
import com.farsunset.lvxin.model.dto.BaseResult;
import com.farsunset.lvxin.service.FileManagerService;
import com.farsunset.lvxin.service.GroupMemberService;
import com.farsunset.lvxin.service.GroupService;
import com.farsunset.lvxin.service.UserService;
import com.farsunset.lvxin.util.Constants;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/web")
public class WebClientController {

	@Resource
	private UserService userService;
	@Resource
	private GroupService groupService;
	@Resource
	private GroupMemberService groupMemberService;

	@Resource
	private FileManagerService fileManagerServiceProxy;

	@Value("${web.file.url}")
	private String url;

	@GetMapping(value = "/group/members")
	public MembersResult listMember(@RequestParam("id") Long groupId) {
		List<User> memberList = groupMemberService.getUserList(groupId);
		User user = groupService.queryFounder(groupId);
		return MembersResult.build(user, memberList);
	}

	@GetMapping(value = "/main")
	public MainResult main(String account) {
		User user = userService.get(account);
		List<User> friendList = userService.getAll();
		List<Group> groupList = groupService.getRelevantList(account);
		return MainResult.build(user, friendList, groupList);
	}


	@PostMapping(value = "/file")
	public BaseResult file(MultipartFile file) {
		String key = UUID.randomUUID().toString().replaceAll("-","");
		fileManagerServiceProxy.upload(file, Constants.Bucket.CHAT_SPACE, key);

		BaseResult result = new BaseResult();
		result.setCode(0);
		HashMap<String,String> data = new HashMap<>();
		data.put("src",String.format(url,Constants.Bucket.CHAT_SPACE, key));
		data.put("name",file.getOriginalFilename());
		result.setData(data);

		return result;
	}

	@PostMapping(value = "/image")
	public BaseResult image(MultipartFile file) {
		String key = UUID.randomUUID().toString().replaceAll("-","");
		fileManagerServiceProxy.upload(file, Constants.Bucket.CHAT_SPACE, key);

		BaseResult result = new BaseResult();
		result.setCode(0);
		HashMap<String,String> data = new HashMap<>();
		data.put("src",String.format(url,Constants.Bucket.CHAT_SPACE, key));
		result.setData(data);

		return result;
	}
}
