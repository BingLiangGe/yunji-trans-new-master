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
import com.farsunset.lvxin.service.ConfigService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Map;

@RestController
@RequestMapping("/api/config")
public class APIConfigController {

	@Resource
	private ConfigService configService;

	@GetMapping(value = "/list/{domain}")
	public BaseResult list(@PathVariable String domain) {

		return BaseResult.makeDataList(configService.queryListByDomain(domain));
	}

	@GetMapping(value = "/version/{domain}/{versionCode}")
	public BaseResult getNewVersion(@PathVariable String domain, @PathVariable int versionCode) {
		Map<String, String> map = configService.queryMapByDomain(domain);
		String newVersionCode = map.get("versionCode");
		if (newVersionCode == null || Integer.parseInt(newVersionCode) <= versionCode) {
			return BaseResult.make(HttpStatus.NOT_FOUND.value());
		}
		return BaseResult.makeData(map);
	}

}
