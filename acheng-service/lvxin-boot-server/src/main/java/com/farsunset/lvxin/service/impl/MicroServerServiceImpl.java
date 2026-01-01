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

import com.farsunset.lvxin.cim.push.MicroServerMessagePusher;
import com.farsunset.lvxin.model.MicroServer;
import com.farsunset.lvxin.model.MicroServerMenu;
import com.farsunset.lvxin.repository.MicroServerMenuRepository;
import com.farsunset.lvxin.repository.MicroServerRepository;
import com.farsunset.lvxin.repository.specification.MicroServerSpecification;
import com.farsunset.lvxin.service.FileManagerService;
import com.farsunset.lvxin.service.MicroServerService;
import com.farsunset.lvxin.template.MicroServerRedisTemplate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class MicroServerServiceImpl implements MicroServerService {

	private final static String ICON_DIR = "microserver-icon";

	@Resource
	private MicroServerRepository microServerRepository;

	@Resource
	private MicroServerMenuRepository microServerMenuRepository;

	@Resource
	private MicroServerMessagePusher serverMessagePusher;

	@Resource
	private FileManagerService fileManagerServiceProxy;

	@Resource
	private MicroServerRedisTemplate microServerRedisTemplate;

	@Override
	public MicroServer queryById(String account) {

		MicroServer server = microServerRedisTemplate.get(account);

		if (server == null) {
			server = microServerRepository.findOne(account);
			microServerRedisTemplate.saveOrRemove(account, server);
		}

		return server;
	}


	@Override
	public void update(MicroServer microServer) {
		microServerRepository.saveAndFlush(microServer);
		microServerRedisTemplate.save(microServer);
		serverMessagePusher.broadcastOnInfoUpdated(microServer);
	}


	@Override
	public void save(MicroServer microServer) {
		MicroServer target = microServerRepository.findOne(microServer.getAccount());
		if (target != null) {
			throw new IllegalArgumentException();
		}

		microServer.setState(MicroServer.STATE_NORMAL);
		microServer.setTimestamp(System.currentTimeMillis());
		microServerRepository.save(microServer);
		microServerRedisTemplate.save(microServer);

	}


	@Override
	public void delete(String account) {
		microServerRepository.delete(account);
		microServerMenuRepository.deleteByAccount(account);
		microServerRedisTemplate.remove(account);

		serverMessagePusher.broadcastOnDelete(account);
	}

	@Override
	public Page<MicroServer> queryPage(MicroServer model, Pageable pageable) {

		return this.microServerRepository.findAll(MicroServerSpecification.of(model), pageable);
	}

	@Override
	public List<MicroServer> queryListByUserAccount(String account) {
		List<MicroServer> list = microServerRepository.queryListByUserAccount(account);
		for (MicroServer pub : list) {
			Set<MicroServerMenu> menuList = new HashSet<>(microServerMenuRepository.getList(pub.getAccount()));
			pub.setMenuList(menuList);
		}
		return list;
	}

	@Override
	public void updateLogo(String account, MultipartFile file) {
		fileManagerServiceProxy.upload(file, ICON_DIR, account);
		serverMessagePusher.broadcastOnLogoUpdated(account);
	}


	@Override
	public List<MicroServer> queryAll() {
		return microServerRepository.findAll();
	}

	@Override
	public MicroServer queryByKeyword(String keyword) {
		return microServerRepository.findFirstByName(keyword);
	}

}
