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

import com.farsunset.lvxin.cim.push.BroadcastMessagePusher;
import com.farsunset.lvxin.model.Message;
import com.farsunset.lvxin.model.MicroApp;
import com.farsunset.lvxin.repository.MessageRepository;
import com.farsunset.lvxin.repository.MicroAppRepository;
import com.farsunset.lvxin.service.FileManagerService;
import com.farsunset.lvxin.service.MicroAppService;
import com.farsunset.lvxin.template.MicroAppRedisTemplate;
import com.farsunset.lvxin.util.Constants;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.List;

/*
 * 小程序
 */
@Service
public class MicroAppServiceImpl implements MicroAppService {

	private final static String ICON_DIR = "microapp-icon";

	@Resource
	private FileManagerService fileManagerServiceProxy;
	 
	@Resource
	private MicroAppRepository microappRepository;

	@Resource
	private MessageRepository messageRepository;

	@Resource
	private BroadcastMessagePusher broadcastMessagePusher;
	
	@Resource
	private MicroAppRedisTemplate microAppRedisTemplate;

	@Override
	public Page<MicroApp> queryByPage(MicroApp app, Pageable page) {
		return microappRepository.findAll(page);
	}



	@Override
	public void save(MicroApp app) {
		app.setTimestamp(System.currentTimeMillis());
		microappRepository.save(app);
		microAppRedisTemplate.save(app);
	}



	@Override
	public void update(MicroApp app) {
		microappRepository.saveAndFlush(app);
		microAppRedisTemplate.save(app);
	}


	@Override
	public void delete(String  code) {
		MicroApp app = microappRepository.findOne(code);
		microappRepository.delete(app);
		microAppRedisTemplate.delete(app);
	}

	@Override
	public boolean isExist(String code) {
		return microappRepository.count(code) > 0;
	}

	@Override
	public MicroApp queryById(String code) {
		return microappRepository.findOne(code);
	}

	
	@Override
	public List<MicroApp> queryAll() {
		List<MicroApp> list = microAppRedisTemplate.getAll();
		if(list == null || list.isEmpty()) {
			list = microappRepository.findAll(Sort.by("sort").ascending());
			microAppRedisTemplate.save(list);
		}
		return list;
	}


	@Override
	public void updateLogo(String code, MultipartFile file) {
		fileManagerServiceProxy.upload(file, ICON_DIR, code);
		messageRepository.deleteBySenderAndAction(code, Constants.MessageAction.ACTION_300);
		broadcastOnLogoChanged(code);
	}

	private void broadcastOnLogoChanged(String code) {
		Message message = new Message();
		message.setAction(Constants.MessageAction.ACTION_300);
		message.setSender(code);
		broadcastMessagePusher.push(message);
	}
 
}
