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

import com.farsunset.lvxin.model.User;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class MembersResult {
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

	public static MembersResult build(User user, List<User> friendList) {

		HttpServletRequest request = ((ServletRequestAttributes) (RequestContextHolder.currentRequestAttributes())).getRequest();
		String path = request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort()
				+ request.getContextPath();
		MembersResult result = new MembersResult();
		result.path = path;
		result.data.put("owner", result.coverToMine(user));
		result.data.put("members", friendList.size());
		result.data.put("list", result.coverToMemberList(friendList));

		return result;
	}

	public static class Mine {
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

	private List<Mine> coverToMemberList(List<User> friendList) {
		List<Mine> fgList = new ArrayList<>();
		for (User user : friendList) {
			fgList.add(coverToMine(user));
		}
		return fgList;
	}

	private Mine coverToMine(User user) {
		Mine mine = new Mine();
		mine.username = user.getName();
		mine.status = "1";
		mine.id = user.getAccount();
		mine.sign = user.getMotto();
		mine.avatar = path + "/files/user-icon/" + user.getAccount();
		return mine;
	}
}