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

import com.farsunset.lvxin.model.MomentRule;
import com.farsunset.lvxin.model.dto.BaseResult;
import com.farsunset.lvxin.mvc.annotation.TokenAccount;
import com.farsunset.lvxin.service.MomentRuleService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/api/moment/rule")
public class APIMomentRuleController {

	@Resource
	private MomentRuleService momentRuleService;

	@GetMapping(value = "/list")
	public BaseResult list(@TokenAccount String account) {

		return BaseResult.makeDataList(momentRuleService.queryList(account));
	}

	@PostMapping(value = "/{target}/{type}")
	public BaseResult save(@PathVariable String target,@PathVariable int type,@TokenAccount String account) {
		MomentRule rule = new MomentRule();
		rule.setTarget(target);
		rule.setType(type);
		rule.setSource(account);
		momentRuleService.save(rule);
		return BaseResult.make();
	}

	@DeleteMapping(value = "/{target}/{type}")
	public BaseResult delete(@PathVariable String target,@PathVariable int type, @TokenAccount String account) {
		MomentRule rule = new MomentRule();
		rule.setTarget(target);
		rule.setType(type);
		rule.setSource(account);
		momentRuleService.delete(rule);
		return BaseResult.make();
	}

}
