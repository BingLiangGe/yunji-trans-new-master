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
package com.farsunset.lvxin.service.impl;

import com.farsunset.lvxin.feign.ISubscriberEventServiceProxy;
import com.farsunset.lvxin.model.Subscriber;
import com.farsunset.lvxin.model.User;
import com.farsunset.lvxin.model.message.bean.MicroEvent;
import com.farsunset.lvxin.repository.SubscriberRepository;
import com.farsunset.lvxin.service.SubscriberService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class SubscriberServiceImpl implements SubscriberService {

	@Resource
	private SubscriberRepository subscriberRepository;
	@Resource
	private ISubscriberEventServiceProxy subscriberEventServiceProxy;


	@Override
	public void add(Subscriber subscriber) {

		boolean isSubscribed = subscriberRepository.exists(subscriber.getTarget(),subscriber.getAccount());
		if (isSubscribed) {
			return;
		}
		subscriber.setTimestamp(System.currentTimeMillis());
		subscriberRepository.save(subscriber);
		subscriberEventServiceProxy.notify(subscriber, MicroEvent.EVENT_ACTION_SUBSCRIBE);
	}


	@Override
	public void delete(Subscriber subscriber) {

		subscriberRepository.delete(subscriber.getAccount(), subscriber.getTarget());
		subscriberEventServiceProxy.notify(subscriber, MicroEvent.EVENT_ACTION_UNSUBSCRIBE);
	}

	@Override
	public List<User> findUserList(String target) {
		return subscriberRepository.findUserList(target);
	}

}
