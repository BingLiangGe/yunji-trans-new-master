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

import com.farsunset.cim.sdk.server.model.CIMSession;
import com.farsunset.lvxin.model.dto.BaseResult;
import com.farsunset.lvxin.mvc.annotation.TokenAccount;
import com.farsunset.lvxin.service.CIMSessionService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("/api/cimsession")
public class APISessionController {

	@Resource
	private CIMSessionService cimSessionService;

	@PostMapping(value = "/apns/open")
	public BaseResult openApns(@TokenAccount String account) {

		CIMSession session = cimSessionService.get(account);
		if (session != null) {
			session.setApns(CIMSession.APNS_ON);
			cimSessionService.save(session);
		}
		return BaseResult.make();
	}

	@PostMapping(value = "/apns/close")
	public BaseResult closeApns(@TokenAccount String account) {


		CIMSession session = cimSessionService.get(account);
		if (session != null) {
			session.setApns(CIMSession.APNS_OFF);
			cimSessionService.save(session);
		}
		return BaseResult.make();
	}
}
