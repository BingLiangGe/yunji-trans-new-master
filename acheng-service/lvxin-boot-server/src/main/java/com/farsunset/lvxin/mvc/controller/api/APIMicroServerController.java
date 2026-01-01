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
package com.farsunset.lvxin.mvc.controller.api;

import com.farsunset.lvxin.model.dto.BaseResult;
import com.farsunset.lvxin.mvc.annotation.TokenAccount;
import com.farsunset.lvxin.service.MicroServerService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("/api/microserver")
public class APIMicroServerController {

	@Resource
	private MicroServerService microServerService;

	@GetMapping(value = "/{account}")
	public BaseResult detailed(@PathVariable String account) {

		return BaseResult.makeData(microServerService.queryById(account));
	}
	
	@GetMapping(value = "/search/{keyword}")
	public BaseResult search(@PathVariable String keyword) {

		return BaseResult.makeData(microServerService.queryByKeyword(keyword));
	}

	@GetMapping(value = "/list/me")
	public BaseResult list(@TokenAccount String account) {

		return BaseResult.makeDataList(microServerService.queryListByUserAccount(account));
	}

	@GetMapping(value = "/list")
	public BaseResult list() {

		return BaseResult.makeDataList(microServerService.queryAll());
	}

}
