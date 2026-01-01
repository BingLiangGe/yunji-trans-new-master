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

import com.farsunset.lvxin.model.Tag;
import com.farsunset.lvxin.model.dto.BaseResult;
import com.farsunset.lvxin.mvc.annotation.TokenAccount;
import com.farsunset.lvxin.service.TagService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/tag")
public class APITagController {

	@Resource
	private TagService tagService;


	@DeleteMapping(value = "/member")
	public BaseResult remove(Tag tag) {
		List<String> removeList = Arrays.asList(tag.getAccount().split(","));
		tagService.remove(tag.getId(),removeList);
		return BaseResult.make();
	}

	@PostMapping(value = "/member")
	public BaseResult add(Tag tag) {
		List<String> addList = Arrays.asList(tag.getAccount().split(","));
		tagService.add(tag.getId(),addList);
		return BaseResult.make();
	}

	@DeleteMapping(value = "/{id}")
	public BaseResult delete(@PathVariable long id) {
		tagService.delete(id);
		return BaseResult.make();
	}

	@PostMapping(value = "")
	public BaseResult create(@TokenAccount String account,  Tag tag) {

		tag.setSource(account);
		tagService.save(tag);
		
		return BaseResult.makeData(tag.getId());
	}
	
	@PatchMapping(value = "")
	public BaseResult update(Tag tag) {
		
		tagService.update(tag);

		return BaseResult.make();
	}
}
