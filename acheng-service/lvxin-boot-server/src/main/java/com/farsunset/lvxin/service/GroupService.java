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

import com.farsunset.lvxin.model.Group;
import com.farsunset.lvxin.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface GroupService {

	void add(Group group);

	void updateName(long id, String name) throws Exception;
	
	void updateSummary(long id, String summary);
	
	void updateLogo(long id);

	void delete(String account);

	void delete(long id);

	List<Group> getRelevantList(String account);

	List<Group> queryAll();

	Group queryById(long id);
	
	Group queryByKeyword(String keyword);

	User queryFounder(long id);

	Page<Group> queryPage(Group group, Pageable page);
}
