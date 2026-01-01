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
package com.farsunset.lvxin.cim.push;

import com.farsunset.lvxin.model.Message;
import com.farsunset.lvxin.util.Constants;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.HashMap;

@Component
public class MessagePusherProxy{

	@Resource
	private ApplicationContext applicationContext;

	private static final HashMap<String,Class<? extends BaseMessagePusher>> PUSHER_MAP = new HashMap<>();

	static {

		PUSHER_MAP.put(Constants.MessageAction.ACTION_0, DefaultMessagePusher.class);

		PUSHER_MAP.put(Constants.MessageAction.ACTION_1, GroupMessagePusher.class);
	}


	public void push(Message message) {

		BaseMessagePusher pusher = getMessagePusher(message.getAction());
		
		pusher.preHandle(message);
		
		pusher.push(message);

	}

	private BaseMessagePusher getMessagePusher(String action) {

		Class<? extends BaseMessagePusher> handlerClass = PUSHER_MAP.get(action);
		if (handlerClass==null){
			handlerClass = DefaultMessagePusher.class;
		}
		return applicationContext.getBean(handlerClass);
	}

}
