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
package com.farsunset.lvxin.cim.handler;

import com.farsunset.cim.sdk.server.handler.CIMRequestHandler;
import com.farsunset.cim.sdk.server.model.CIMSession;
import com.farsunset.cim.sdk.server.model.ReplyBody;
import com.farsunset.cim.sdk.server.model.SentBody;
import com.farsunset.lvxin.service.CIMSessionService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 记录客户端上传的位置信息，用于需要使用位置的相关服务
 */
@Component
public class LocationHandler implements CIMRequestHandler {
	@Resource
	private CIMSessionService cimSessionService;
	 
	@Override
	public void process(CIMSession session, SentBody body) {

		ReplyBody reply = new ReplyBody();
		reply.setKey(body.getKey());
		reply.setCode(HttpStatus.OK.value());
		reply.setTimestamp(System.currentTimeMillis());

		String account = body.get("account");
		Double longitude = Double.parseDouble(body.get("longitude"));
		Double latitude = Double.parseDouble(body.get("latitude"));
		String location = body.get("location");
		session = cimSessionService.get(account);
		session.setLongitude(longitude);
		session.setLatitude(latitude);
		session.setLocation(location);
		session.write(reply);
		
		cimSessionService.save(session);

	}
}
