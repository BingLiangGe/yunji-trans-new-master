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

import com.farsunset.lvxin.model.MicroServerMenu;
import com.farsunset.lvxin.model.dto.BaseResult;
import com.farsunset.lvxin.service.MicroServerMenuService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Controller
@RequestMapping("/dashboard/microserver/menu")
public class MicroServerMenuController {

	@Resource
	private MicroServerMenuService microServerMenuService;

	@GetMapping(value = "/list")
	public @ResponseBody BaseResult list(String account) {
		return BaseResult.makeDataList(microServerMenuService.queryList(account));
	}

	@GetMapping(value = "/list/root/{account}")
	public @ResponseBody BaseResult rootList(@PathVariable String account) {
		return BaseResult.makeDataList(microServerMenuService.queryRootList(account));
	}

	@GetMapping(value = "/list/child/{id}")
	public @ResponseBody BaseResult childList(@PathVariable long id) {
		return BaseResult.makeDataList(microServerMenuService.queryChildList(id));
	}

	@GetMapping(value = "/{id}")
	public @ResponseBody BaseResult detailed(@PathVariable long id) {
		return BaseResult.makeData(microServerMenuService.queryById(id));
	}

	@PatchMapping(value = "")
	public @ResponseBody BaseResult update(MicroServerMenu menu) {

		if (microServerMenuService.isExist(menu.getId(),menu.getAccount(),menu.getCode())){
			return BaseResult.make(HttpStatus.CONFLICT.value());
		}

		MicroServerMenu target = microServerMenuService.queryById(menu.getId());
		target.setName(menu.getName());
		target.setType(menu.getType());
		target.setContent(menu.getContent());
		target.setCode(menu.getCode());
		target.setSort(menu.getSort());
		microServerMenuService.update(target);
		return BaseResult.make();
	}

	@PostMapping(value = "")
	public @ResponseBody BaseResult add(MicroServerMenu menu) {

		if (microServerMenuService.isExist(menu.getAccount(),menu.getCode())){
			return BaseResult.make(HttpStatus.CONFLICT.value());
		}

		microServerMenuService.add(menu);
		return BaseResult.makeData(menu.getId());
	}

	@DeleteMapping(value = "/{id}")
	public @ResponseBody BaseResult delete(@PathVariable Long id) {
		microServerMenuService.delete(id);
		return BaseResult.make();
	}
}
