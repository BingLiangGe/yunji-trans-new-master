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
import com.farsunset.lvxin.exception.IllegalExceedRootLimitException;
import com.farsunset.lvxin.exception.IllegalExceedSubLimitException;
import com.farsunset.lvxin.model.Message;
import com.farsunset.lvxin.model.MicroServerMenu;
import com.farsunset.lvxin.repository.MessageRepository;
import com.farsunset.lvxin.repository.MicroServerMenuRepository;
import com.farsunset.lvxin.service.MicroServerMenuService;
import com.farsunset.lvxin.util.Constants;
import com.farsunset.lvxin.util.JSONUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class MicroServerMenuServiceImpl implements MicroServerMenuService {

	@Resource
	private MicroServerMenuRepository microServerMenuRepository;

	@Resource
	private MessageRepository messageRepository;

	@Resource
	private MicroServerMessagePusher microServerMessagePusher;


	@Override
	public void delete(Long id) {
		String account = microServerMenuRepository.findAccount(id);
		microServerMenuRepository.deleteById(id);
		broadcastOnMenuUpdated(account);
	}

	@Override
	public MicroServerMenu queryById(long id) {
		return microServerMenuRepository.findById(id).orElse(null);
	}


	@Override
	public void update(MicroServerMenu menu) {

		microServerMenuRepository.saveAndFlush(menu);

		broadcastOnMenuUpdated(menu.getAccount());
	}


	@Override
	public void add(MicroServerMenu menu) {

		if (menu.getType() == MicroServerMenu.ACTION_ROOT
				&& microServerMenuRepository.countRoot(menu.getAccount()) >= Constants.MAX_PUB_ROOT_MENU) {
			throw new IllegalExceedRootLimitException();
		}
		if (menu.getFid() != null
				&& microServerMenuRepository.countChild(menu.getFid()) >= Constants.MAX_PUB_SUB_MENU) {
			throw new IllegalExceedSubLimitException();
		}

		if (StringUtils.isBlank(menu.getContent())) {
			menu.setContent(null);
		}

		microServerMenuRepository.save(menu);

		broadcastOnMenuUpdated(menu.getAccount());
	}

	@Override
	public List<MicroServerMenu> queryList(String account) {
		return microServerMenuRepository.getList(account);
	}

	@Override
	public List<MicroServerMenu> queryChildList(long fid) {
		return microServerMenuRepository.queryChildList(fid);
	}

	@Override
	public List<MicroServerMenu> queryRootList(String account) {
		return microServerMenuRepository.queryRootList(account);
	}

	@Override
	public boolean isExist(String account, String code) {
		return microServerMenuRepository.hasExistThisCode(account,code);
	}

	@Override
	public boolean isExist(Long id, String account, String code) {
		return microServerMenuRepository.hasExistThisCode(id,account,code);
	}

	/**
	 * 通知关注的用户，公账号菜单更新了
	 * 
	 * @param account 公众号账号
	 */
	private void broadcastOnMenuUpdated(String account) {

		messageRepository.deleteBySenderAndAction(account, Constants.MessageAction.ACTION_204);

		Message message = new Message();
		message.setSender(account);
		message.setReceiver(account);
		message.setAction(Constants.MessageAction.ACTION_204);
		message.setContent(JSONUtils.toJSONString(microServerMenuRepository.getList(account)));
		microServerMessagePusher.push(message);
	}

}
