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

import com.farsunset.lvxin.cim.push.BroadcastMessagePusher;
import com.farsunset.lvxin.cim.push.MessagePusherProxy;
import com.farsunset.lvxin.model.Message;
import com.farsunset.lvxin.model.dto.BaseResult;
import com.farsunset.lvxin.mvc.annotation.PageNumber;
import com.farsunset.lvxin.service.MessageService;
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
@RequestMapping("/dashboard/message")
public class MessageController {

	@Resource
	private MessageService messageService;

	@Resource
	private MessagePusherProxy messagePusherProxy;

	@Resource
	private BroadcastMessagePusher broadcastMessagePusher;

	@GetMapping(value = "/list")
	public String list(@RequestParam(required = false) String sender,
					   @RequestParam(required = false) String receiver,
					   @RequestParam(required = false) String action,
					   @RequestParam(required = false) String format,
					   @RequestParam(required = false) String state,
					   @PageNumber int currentPage, Model model) {
		Pageable pageable = PageRequest.of(currentPage, Constants.PAGE_SIZE, Sort.by(Sort.Order.desc("timestamp")));

		Message condition = new Message();
		condition.setSender(sender);
		condition.setReceiver(receiver);
		condition.setAction(action == null ? Constants.MessageAction.ACTION_0 : action);
		condition.setFormat(format);
		condition.setState(state);

		Page<Message> page = messageService.queryPage(condition, pageable);
		model.addAttribute("page", page);
		model.addAttribute("message", condition);
		return "dashboard/message/manage";

	}

	@DeleteMapping(value = "/{id}")
	public @ResponseBody BaseResult delete(@PathVariable long id){
		messageService.delete(id);
		return BaseResult.make();
	}

	@GetMapping(value ="/{id}")
	public @ResponseBody BaseResult get(@PathVariable long id){
		return BaseResult.makeData(messageService.queryById(id));
	}

	
	@PostMapping(value = "/broadcast")
	public @ResponseBody BaseResult broadcast(Message message) {
		broadcastMessagePusher.push(message);
		return BaseResult.make();
	}

	@PostMapping(value = "/broadcast/online")
	public @ResponseBody BaseResult broadcastOnline(Message message) {
		broadcastMessagePusher.pushOnline(message);
		return BaseResult.make();
	}

	@PostMapping(value = "/send")
	public @ResponseBody BaseResult send(Message message) {
		messagePusherProxy.push(message);
		return BaseResult.make();
	}

}
