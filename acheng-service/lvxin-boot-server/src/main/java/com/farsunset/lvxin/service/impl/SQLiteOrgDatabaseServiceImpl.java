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
//import com.farsunset.lvxin.model.Organization;
//import com.farsunset.lvxin.repository.SQLiteOrgRepository;
//import com.farsunset.lvxin.service.OrganizationService;
//import com.farsunset.lvxin.service.SQLiteDatabaseService;
//import com.farsunset.lvxin.util.Constants;
//import org.springframework.stereotype.Service;
//
//import javax.annotation.Resource;
//import java.io.File;
//import java.util.stream.Collectors;
//
//@Service
//public class SQLiteOrgDatabaseServiceImpl implements SQLiteDatabaseService<Organization, String> {
//
//    @Resource
//    private SQLiteOrgRepository sqLiteRepository;
//
//    @Resource
//    private OrganizationService organizationService;
//
//    @Resource
//    private BroadcastMessagePusher broadcastMessagePusher;
//
//    @Resource
//    private LocalFileManagerServiceImpl localFileManagerService;
//
//    @Override
//    public void initDatabase() {
//        File bucket = localFileManagerService.getBucket(Constants.Bucket.SQLITE);
//        sqLiteRepository.initDatabase(bucket);
//        createDatabaseQuietly();
//    }
//
//    @Override
//    public boolean isDbFileReady() {
//        File dbFile = sqLiteRepository.getDatabaseFile();
//        return dbFile.exists() && dbFile.length() > 0;
//    }
//
//    @Override
//    public File getDatabaseFile() {
//        return sqLiteRepository.getDatabaseFile();
//    }
//
//    @Override
//    public void add(Organization org) {
//        sqLiteRepository.add(org);
//        notification();
//    }
//
//    @Override
//    public void update(Organization org) {
//        sqLiteRepository.update(org);
//        notification();
//    }
//
//    @Override
//    public void delete(String code) {
//        sqLiteRepository.delete(code);
//        notification();
//    }
//
//    @Override
//    public void createDatabaseQuietly() {
//        createDatabaseFile();
//        sqLiteRepository.add(organizationService.queryList().stream().filter(Organization::getAutoRelationship).collect(Collectors.toList()));
//    }
//
//    @Override
//    public void createDatabaseNotify() {
//        createDatabaseQuietly();
//        notification();
//    }
//
//    /**
//     * 基础数据变更，发送通知给所有在线用户更新数据
//     */
//    private void notification() {
//        Message message = new Message();
//        message.setAction(Constants.MessageAction.ACTION_997);
//        message.setSender(Constants.SYSTEM);
//        broadcastMessagePusher.pushOnline(message);
//    }
//}
