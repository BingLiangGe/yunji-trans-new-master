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

import com.farsunset.lvxin.model.Config;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

public interface ConfigService {

	Config queryById(long id);

	void save(Config config);

	void update(Config config);

	boolean isExist(String domain, String key);

	boolean isExist(long id, String domain, String key);

	List<Config> queryListByDomain(String domain);

	Map<String, String> queryMapByDomain(String domain);

	void delete(long id);

	List<Config> queryList(Config config);

	Page<Config> queryPage(Config config, Pageable pageable);

}
