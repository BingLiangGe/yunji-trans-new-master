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
package com.farsunset.lvxin.mvc.controller.dashboard;

import com.farsunset.lvxin.model.Config;
import com.farsunset.lvxin.model.dto.BaseResult;
import com.farsunset.lvxin.mvc.annotation.PageNumber;
import com.farsunset.lvxin.service.ConfigService;
import com.farsunset.lvxin.util.Constants;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Controller
@RequestMapping("/dashboard/config")
public class ConfigController {

	@Resource
	private ConfigService configService;

	@GetMapping(value = "/list")
	public String list(Config config, @PageNumber int currentPage, Model model) {
		Pageable pageable =PageRequest.of(currentPage, Constants.PAGE_SIZE);
		Page<Config> page = configService.queryPage(config, pageable);
		model.addAttribute("page", page);
		model.addAttribute("config", config);
		return "dashboard/config/manage";
	}

	@PatchMapping(value = "")
	public @ResponseBody BaseResult update(Config config) {

		if (config.getId() == null
		        || StringUtils.isBlank(config.getDomain())
				|| StringUtils.isBlank(config.getName())
				|| StringUtils.isBlank(config.getValue())) {
			return BaseResult.make(HttpStatus.BAD_REQUEST.value());
		}

		if (configService.isExist(config.getId(),config.getDomain(),config.getName())){
			return BaseResult.make(HttpStatus.CONFLICT.value());
		}

		configService.update(config);

		return BaseResult.make();
	}

	@PostMapping(value = "")
	public @ResponseBody BaseResult save(Config config) {

		if (StringUtils.isBlank(config.getDomain())
				|| StringUtils.isBlank(config.getName())
				|| StringUtils.isBlank(config.getValue())) {
			return BaseResult.make(HttpStatus.BAD_REQUEST.value());
		}

		if (configService.isExist(config.getDomain(),config.getName())){
			return BaseResult.make(HttpStatus.CONFLICT.value());
		}

		configService.save(config);

		return BaseResult.make();
	}

	@DeleteMapping(value = "/{id}")
	public @ResponseBody BaseResult delete(@PathVariable long id) {
		configService.delete(id);
		return BaseResult.make();
	}

	@GetMapping(value = "/{id}")
	public @ResponseBody BaseResult get(@PathVariable long id) {
		return BaseResult.makeData(configService.queryById(id));
	}

}
