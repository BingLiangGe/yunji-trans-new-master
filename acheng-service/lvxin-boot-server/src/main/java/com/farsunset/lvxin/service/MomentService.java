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

import com.farsunset.lvxin.model.Moment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface MomentService {
	void add(Moment moment);

	void delete(long id);

	void deleteBatch(String account);

	/**
	 * 查询空间时间线列表
	 * 
	 * @param account
	 *            用户账户，用于 过滤空间访问限制相关逻辑
	 * @param page
	 *            分页信息
	 * @return
	 */
	Page<Moment> queryTimelineByPage(String account, Pageable page);

	/**
	 * 查询某个用户的空间记录
	 * 
	 * @param account
	 *            用户账户
	 * @param page
	 *            分页信息
	 * @return
	 */
	Page<Moment> queryByPage(String account, Pageable page);

	/**
	 * 后台管理页面查询空间记录
	 * 
	 * @param moment
	 *            条件信息
	 * @param page
	 *            分页信息
	 * @return
	 */
	Page<Moment> queryByPage(Moment moment, Pageable page);

	Moment queryById(long id);
}
