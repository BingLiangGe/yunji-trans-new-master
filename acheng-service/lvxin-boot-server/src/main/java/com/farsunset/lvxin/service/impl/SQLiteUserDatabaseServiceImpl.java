package com.farsunset.lvxin.service.impl;///*
// * Copyright 2013-2019 Xia Jun(3979434@qq.com).
// *
// * Licensed under the Apache License, Version 2.0 (the "License");
// * you may not use this file except in compliance with the License.
// * You may obtain a copy of the License at
// *
// *      http://www.apache.org/licenses/LICENSE-2.0
// *
// * Unless required by applicable law or agreed to in writing, software
// * distributed under the License is distributed on an "AS IS" BASIS,
// * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// * See the License for the specific language governing permissions and
// * limitations under the License.
// *
// ***************************************************************************************
// *                                                                                     *
// *                        Website : http://www.farsunset.com                           *
// *                                                                                     *
// ***************************************************************************************
// */
//package com.farsunset.lvxin.service.impl;
//
//import com.farsunset.lvxin.cim.push.BroadcastMessagePusher;
//import com.farsunset.lvxin.model.Message;
//import com.farsunset.lvxin.model.User;
//import com.farsunset.lvxin.repository.SQLiteUserRepository;
//import com.farsunset.lvxin.repository.UserRepository;
//import com.farsunset.lvxin.service.SQLiteDatabaseService;
//import com.farsunset.lvxin.util.Constants;
//import org.springframework.stereotype.Service;
//
//import javax.annotation.Resource;
//import java.io.File;
//
//@Service
//public class SQLiteUserDatabaseServiceImpl implements SQLiteDatabaseService<User,String> {
//
//	@Resource
//	private UserRepository userRepository;
//
//	@Resource
//	private BroadcastMessagePusher broadcastMessagePusher;
//
//	@Resource
//	private LocalFileManagerServiceImpl localFileManagerService;
//
//	@Resource
//	private SQLiteUserRepository sqLiteRepository;
//
//	@Override
//	public void initDatabase() {
//		File bucket = localFileManagerService.getBucket(Constants.Bucket.SQLITE);
//		sqLiteRepository.initDatabase(bucket);
//		createDatabaseQuietly();
//	}
//
//	@Override
//	public void add(User model) {
//		sqLiteRepository.add(model);
//		notification();
//	}
//
//	@Override
//	public void update(User model) {
//		sqLiteRepository.update(model);
//		notification();
//	}
//
//	@Override
//	public void delete(String account) {
//		sqLiteRepository.delete(account);
//		notification();
//	}
//
//	@Override
//	public void createDatabaseQuietly() {
//		sqLiteRepository.save(userRepository.findAll());
//	}
//
//	@Override
//	public void createDatabaseNotify() {
//		sqLiteRepository.save(userRepository.findAll());
//		notification();
//	}
//
//
//	@Override
//	public boolean isDbFileReady() {
//		File dbFile = sqLiteRepository.getDatabaseFile();
//		return dbFile.exists() && dbFile.length() > 0;
//	}
//	@Override
//	public File getDatabaseFile() {
//		return sqLiteRepository.getDatabaseFile();
//	}
//
//	/**
//	 * 基础数据变更，发送通知给所有在线用户更新数据
//	 */
//	private void notification() {
//		Message message = new Message();
//		message.setAction(Constants.MessageAction.ACTION_998);
//		message.setSender(Constants.SYSTEM);
//		broadcastMessagePusher.pushOnline(message);
//	}
//
//
//
//}
