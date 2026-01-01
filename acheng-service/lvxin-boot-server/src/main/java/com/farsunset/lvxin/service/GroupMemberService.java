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

import com.farsunset.lvxin.model.GroupMember;
import com.farsunset.lvxin.model.User;

import java.util.List;

public interface GroupMemberService {

	List<GroupMember> getMemberList(Long id);

	List<String> getMemberAccountList(Long id);

	List<User> getUserList(Long id);

	void add(GroupMember member);

	void save(GroupMember member);


	void remove(Long groupId);

	void remove(GroupMember groupMember);

	void remove(List<String> list, Long id);

	void delete(String account);

    void addMembers(List<GroupMember> groupMembers);
}
