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
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class MainResult {

	private int code;
	private String msg;

	private final HashMap<String, Object> data = new HashMap<>();

	private String path;

	public HashMap<String, Object> getData() {
		return data;
	}

	public int getCode() {
		return code;
	}

	public String getMsg() {
		return msg;
	}

	public static MainResult build(User user, List<User> friendList, List<Group> groupList) {

		HttpServletRequest request = ((ServletRequestAttributes) (RequestContextHolder.currentRequestAttributes())).getRequest();
		String path = request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort() + request.getContextPath();

		MainResult result = new MainResult();
		result.path = path;
		result.data.put("mine", result.coverToMine(user));
		result.data.put("friend", result.coverToFriendGroupList(user, friendList));
		result.data.put("group", result.coverToLayimGroupList(groupList));
		return result;
	}

	static class Mine {
		private String username;
		private String id;
		private String status;
		private String sign;
		private String avatar;

		public String getUsername() {
			return username;
		}

		public String getId() {
			return id;
		}

		public String getStatus() {
			return status;
		}

		public String getSign() {
			return sign;
		}

		public String getAvatar() {
			return avatar;
		}
	}

	static class LayimGroup {
		private String groupname;
		private String id;
		private String avatar;

		public String getGroupname() {
			return groupname;
		}

		public String getId() {
			return id;
		}

		public String getAvatar() {
			return avatar;
		}
	}

	static class FriendGroup {
		private String groupname;
		private final String id = "1";
		private int online;
		private final List<Mine> list = new ArrayList<>();

		public String getGroupname() {
			return groupname;
		}

		public String getId() {
			return id;
		}

		public int getOnline() {
			return online;
		}

		public List<Mine> getList() {
			return list;
		}
	}

	private List<LayimGroup> coverToLayimGroupList(List<Group> groupList) {
		List<LayimGroup> fgList = new ArrayList<>();
		for (Group group : groupList) {
			fgList.add(coverToLayimGroup(group));
		}
		return fgList;
	}

	private List<FriendGroup> coverToFriendGroupList(User user, List<User> friendList) {
		List<FriendGroup> fgList = new ArrayList<>();
		FriendGroup group = new FriendGroup();
		group.groupname = "通讯录";
		for (User friend : friendList) {
			if (!friend.getAccount().equals(user.getAccount())) {
				group.list.add(coverToMine(friend));
				group.online++;
			}
		}
		fgList.add(group);
		return fgList;
	}

	private LayimGroup coverToLayimGroup(Group group) {
		LayimGroup mine = new LayimGroup();
		mine.groupname = group.getName();
		mine.id = String.valueOf(group.getId());
		mine.avatar = path + "/files/group-icon/" + group.getId();
		return mine;
	}

	private Mine coverToMine(User user) {
		Mine mine = new Mine();
		mine.username = user.getName();
		mine.status = "online";
		mine.id = user.getAccount();
		mine.sign = user.getMotto();
		mine.avatar = path + "/files/user-icon/" + user.getAccount();
		return mine;
	}
}