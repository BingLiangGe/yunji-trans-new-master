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

import com.farsunset.lvxin.model.Config;
import com.farsunset.lvxin.repository.ConfigRepository;
import com.farsunset.lvxin.service.ConfigService;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ConfigServiceImpl implements ConfigService {
	@Resource
	private ConfigRepository configRepository;



	@Override
	public void save(Config config) {
		configRepository.save(config);
	}

	@Override
	public Config queryById(long id) {
		return configRepository.findById(id).orElse(null);
	}


	@Override
	public List<Config> queryListByDomain(String domain) {
		return configRepository.queryListByDomain(domain);
	}


	@Override
	public void delete(long id) {
		configRepository.deleteById(id);
	}


	@Override
	public void update(Config config) {
		configRepository.saveAndFlush(config);
	}

	@Override
	public boolean isExist(String domain, String key) {
		return configRepository.count(domain, key) > 0;
	}

	@Override
	public boolean isExist(long id, String domain, String key) {
		return configRepository.count(id, domain, key) > 0;
	}

	@Override
	public List<Config> queryList(Config config) {
		return configRepository.findAll(Example.of(config));
	}

	@Override
	public Map<String, String> queryMapByDomain(String domain) {
		List<Config> dataList = queryListByDomain(domain);
		HashMap<String, String> map = new HashMap<>(dataList.size());
		for (Config config : dataList) {
			map.put(config.getName(), config.getValue());
		}
		return map;
	}

	@Override
	public Page<Config> queryPage(Config config, Pageable pageable) {
		return configRepository.findAll(Example.of(config), pageable);
	}
}
