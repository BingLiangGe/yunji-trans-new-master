package com.farsunset.lvxin.mvc.controller.api;///*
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
//package com.farsunset.lvxin.mvc.controller.api;
//
//import com.farsunset.lvxin.model.Organization;
//import com.farsunset.lvxin.model.User;
//import com.farsunset.lvxin.model.dto.BaseDataResult;
//import com.farsunset.lvxin.mvc.annotation.TokenAccount;
//import com.farsunset.lvxin.service.GroupService;
//import com.farsunset.lvxin.service.MicroServerService;
//import com.farsunset.lvxin.service.SQLiteDatabaseService;
//import com.farsunset.lvxin.service.TagService;
//import org.apache.commons.io.FileUtils;
//import org.apache.commons.io.IOUtils;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//
//import javax.annotation.Resource;
//import javax.servlet.http.HttpServletResponse;
//import java.io.File;
//import java.io.FileInputStream;
//import java.io.IOException;
//import java.nio.file.Files;
//import java.nio.file.Paths;
//
//
//@RestController
//@RequestMapping("/api/base")
//public class APIBaseDataController {
//
//	@Resource
//	private GroupService groupService;
//
//	@Resource
//	private TagService tagService;
//
////	@Resource
////	private SQLiteDatabaseService<Organization,String> sqLiteOrgDatabaseService;
////
////	@Resource
////	private SQLiteDatabaseService<User,String> sqLiteUserDatabaseService;
//
//	@Resource
//	private MicroServerService microServerService;
//
//	@GetMapping(value = "")
//	public BaseDataResult sync(@TokenAccount String account) {
//
//		BaseDataResult result = new BaseDataResult();
//
//		result.tagList = tagService.queryList(account);
//
//		result.groupList = groupService.getRelevantList(account);
//
//		result.microServerList = microServerService.queryListByUserAccount(account);
//
//		return result;
//	}
//
////	@GetMapping(value = "/user/db")
////	public void getUserDb(HttpServletResponse response) throws IOException {
////
////		if (!sqLiteUserDatabaseService.isDbFileReady()) {
////			sqLiteUserDatabaseService.createDatabaseQuietly();
////		}
////
////		File dbFile = sqLiteUserDatabaseService.getDatabaseFile();
////		download(dbFile,response);
////	}
//
////	@GetMapping(value = "/org/db")
////	public void getOrgDb(HttpServletResponse response) throws IOException {
////
////		if (!sqLiteOrgDatabaseService.isDbFileReady()) {
////			sqLiteOrgDatabaseService.createDatabaseQuietly();
////		}
////
////		File dbFile = sqLiteOrgDatabaseService.getDatabaseFile();
////		download(dbFile,response);
////	}
//
//	private void download(File dbFile,HttpServletResponse response) throws IOException {
//		response.setContentType(Files.probeContentType(Paths.get(dbFile.getAbsolutePath())));
//		response.setContentLengthLong(dbFile.length());
//		response.setHeader("Content-Disposition", "attachment;fileName=" + dbFile.getName());
//		FileInputStream stream = FileUtils.openInputStream(dbFile);
//		IOUtils.copy(stream, response.getOutputStream());
//		IOUtils.closeQuietly(stream);
//	}
//}
