package com.farsunset.lvxin.task;///*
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
//package com.farsunset.lvxin.task;
//
//import com.farsunset.lvxin.model.Organization;
//import com.farsunset.lvxin.model.User;
//import com.farsunset.lvxin.service.SQLiteDatabaseService;
//import org.springframework.scheduling.annotation.Scheduled;
//import org.springframework.stereotype.Component;
//
//import javax.annotation.Resource;
//
///**
// * 把用户信息和组织信息 生成sqLite的db文件，同步给客户端
// */
//@Component
//public class SQLiteDatabaseTask {
//
//	@Resource
//	private SQLiteDatabaseService<Organization,String> sqLiteOrgDatabaseService;
//
//	@Resource
//	private SQLiteDatabaseService<User,String>  sqLiteUserDatabaseService;
//
//	/**
//	 * 每天晚上23点重新生成一次
//	 */
//	@Scheduled(cron = "0 0 23 * * ?")
//	public void execute() {
//		sqLiteOrgDatabaseService.createDatabaseQuietly();
//		sqLiteUserDatabaseService.createDatabaseQuietly();
//	}
//}
