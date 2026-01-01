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
import com.farsunset.lvxin.cim.push.BroadcastMessagePusher;
import com.farsunset.lvxin.model.Message;
import com.farsunset.lvxin.service.MessageService;
import com.farsunset.lvxin.util.Constants;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 当客户端修改头像时，发送通知给其他用户，更新该用户的头像
 */
@Component
public class ModifyLogoHandler implements CIMRequestHandler {

	@Resource
	private MessageService messageService;

	@Resource
	private BroadcastMessagePusher broadcastMessagePusher;

	@Override
	public void process(CIMSession session, SentBody body) {

		ReplyBody reply = new ReplyBody();
		reply.setKey(body.getKey());
		reply.setCode(HttpStatus.OK.value());
		reply.setTimestamp(System.currentTimeMillis());

		String account = body.get("account");

		// 删除掉其他用户未接收的头像更新通知
		messageService.deleteBySenderAndAction(account, Constants.MessageAction.ACTION_110);

		sendBroadcast(account);

		session.write(reply);

	}

	private void sendBroadcast(String account) {
		Message updateMessage = new Message();
		updateMessage.setAction(Constants.MessageAction.ACTION_110);
		updateMessage.setContent(account);
		updateMessage.setSender(account);
		broadcastMessagePusher.push(updateMessage);
	}

}
