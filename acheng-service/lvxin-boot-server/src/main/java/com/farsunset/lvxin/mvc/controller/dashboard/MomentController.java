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

import com.farsunset.lvxin.model.Moment;
import com.farsunset.lvxin.model.dto.BaseResult;
import com.farsunset.lvxin.mvc.annotation.PageNumber;
import com.farsunset.lvxin.service.MomentService;
import com.farsunset.lvxin.util.Constants;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Controller
@RequestMapping("/dashboard/moment")
public class MomentController {

	@Resource
	private MomentService momentService;

	@GetMapping(value = "/list")
	public String list(Moment moment, @PageNumber int currentPage, Model model) {
		Pageable pageable = PageRequest.of(currentPage, Constants.PAGE_SIZE, Sort.by(Sort.Order.desc("timestamp")));
		Page<Moment> page = momentService.queryByPage(moment, pageable);
		model.addAttribute("page", page);
		model.addAttribute("moment", moment);
		return "dashboard/moment/manage";
	}

	
	@GetMapping(value = "/{id}")
	public @ResponseBody BaseResult detailed(@PathVariable Long id) {
		return BaseResult.makeData(momentService.queryById(id));
	}
	@DeleteMapping(value = "/{id}")
	public @ResponseBody BaseResult delete(@PathVariable Long id) {
		momentService.delete(id);
		return BaseResult.make();
	}
}
