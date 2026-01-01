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

import com.farsunset.lvxin.model.Moment;
import com.farsunset.lvxin.model.dto.BaseResult;
import com.farsunset.lvxin.mvc.annotation.TokenAccount;
import com.farsunset.lvxin.service.MomentRuleService;
import com.farsunset.lvxin.service.MomentService;
import com.farsunset.lvxin.util.Constants;
import com.farsunset.lvxin.util.PageCompat;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/api/moment")
public class APIMomentController {

	@Resource
	private MomentService momentService;

	@Resource
	private MomentRuleService momentRuleService;

	@PostMapping(value = "")
	public BaseResult publish(Moment moment, @TokenAccount String account) {
		moment.setAccount(account);
		momentService.add(moment);

		return BaseResult.makeData(moment.getId());
	}

	@GetMapping(value = "/list/me/{currentPage}")
	public BaseResult list(@TokenAccount String account, @PathVariable int currentPage) {

		Pageable pageable = PageRequest.of(currentPage, Constants.API_PAGE_SIZE, Sort.by(Sort.Order.desc("timestamp")));
		Page<Moment> page = momentService.queryByPage(account, pageable);

		return PageCompat.transform(page);
	}

	@GetMapping(value = "/list/other/{otherAccount}/{currentPage}")
	public BaseResult list(@TokenAccount String account, @PathVariable String otherAccount, @PathVariable int currentPage) {


		if (momentRuleService.isBeLimiting(account, otherAccount)) {
			return BaseResult.make(HttpStatus.FORBIDDEN.value());
		} else {

			Pageable pageable = PageRequest.of(currentPage, Constants.API_PAGE_SIZE,Sort.by(Sort.Order.desc("timestamp")));
			Page<Moment> page = this.momentService.queryByPage(otherAccount, pageable);
			return PageCompat.transform(page);
		}

	}

	@GetMapping(value = "/timeline/{currentPage}")
	public BaseResult timeline(@TokenAccount String account, @PathVariable int currentPage) {

		Pageable pageable = PageRequest.of(currentPage, Constants.API_PAGE_SIZE);
		Page<Moment> page = momentService.queryTimelineByPage(account, pageable);

		return PageCompat.transform(page);
	}

	@DeleteMapping(value = "/{id}")
	public BaseResult delete( @PathVariable long id) {

		momentService.delete(id);

		return BaseResult.make();
	}

	@GetMapping(value = "/{id}")
	public BaseResult detailed(@PathVariable long id) {

		return BaseResult.makeData(momentService.queryById(id));
	}

}
