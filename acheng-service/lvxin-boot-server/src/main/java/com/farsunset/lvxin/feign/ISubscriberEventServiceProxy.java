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
package com.farsunset.lvxin.feign;

import com.farsunset.lvxin.model.MicroServer;
import com.farsunset.lvxin.model.Subscriber;
import com.farsunset.lvxin.model.message.bean.MicroEvent;
import com.farsunset.lvxin.service.MicroServerService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.net.URI;

@Component
public class ISubscriberEventServiceProxy {

	@Resource
	private MicroServerService microServerService;

	@Resource
	private ISubscriberEventService subscriberEventService;

	@Async(value = "feignTaskExecutor")
	public void notify(Subscriber subscriber, String type) {

		MicroServer microServer = microServerService.queryById(subscriber.getTarget());
		if (microServer == null || StringUtils.isEmpty(microServer.getUrl())) {
			return;
		}

		MicroEvent event = new MicroEvent();
		event.type = type;
		event.account = subscriber.getAccount();

		subscriberEventService.notify(URI.create(microServer.getUrl()),event);
	}

}
