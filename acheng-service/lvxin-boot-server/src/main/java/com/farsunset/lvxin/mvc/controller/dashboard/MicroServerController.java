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

import com.farsunset.lvxin.cim.push.MicroServerMessagePusher;
import com.farsunset.lvxin.model.Message;
import com.farsunset.lvxin.model.MicroServer;
import com.farsunset.lvxin.model.dto.BaseResult;
import com.farsunset.lvxin.mvc.annotation.PageNumber;
import com.farsunset.lvxin.service.MicroServerService;
import com.farsunset.lvxin.util.Constants;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Controller
@RequestMapping("/dashboard/microserver")
public class MicroServerController {

	@Resource
	private MicroServerService microServerService;

	@Resource
	private MicroServerMessagePusher microServerMessagePusher;

	@GetMapping(value = "/list")
	public String list(MicroServer microServer, @PageNumber int currentPage, Model model) {

		Pageable pageable = PageRequest.of(currentPage, Constants.PAGE_SIZE);
		Page<MicroServer> page = microServerService.queryPage(microServer, pageable);
		model.addAttribute("page", page);
		model.addAttribute("microServer", microServer);
		return "dashboard/microserver/manage";

	}

	@GetMapping(value = "/{account}")
	public @ResponseBody BaseResult detailed(@PathVariable String account) {

		return BaseResult.makeData(microServerService.queryById(account));
	}

	@PatchMapping(value = "/base")
	public @ResponseBody BaseResult modifyBasic(MicroServer model) {

		MicroServer target = microServerService.queryById(model.getAccount());
		target.setDescription(model.getDescription());
		target.setWebsite(model.getWebsite());
		target.setGreet(model.getGreet());
		target.setName(model.getName());
		microServerService.update(target);

		return BaseResult.make();
	}

	@PatchMapping(value = "/url")
	public @ResponseBody BaseResult modifyApi(MicroServer model) {
		MicroServer target = microServerService.queryById(model.getAccount());
		target.setUrl(model.getUrl());
		microServerService.update(target);
		return BaseResult.make();
	}

	@PostMapping(value = "")
	public @ResponseBody BaseResult save(MicroServer model) {
		try {
			microServerService.save(model);
		} catch (IllegalArgumentException e) {
			return BaseResult.make(HttpStatus.BAD_REQUEST.value());
		}

		return BaseResult.make();
	}

	@PostMapping(value = "/logo")
	public void setLogo(MultipartFile file, String account, HttpServletResponse response) throws IOException {
		int code = HttpStatus.OK.value();

		if (file == null || ImageIO.read(file.getInputStream()) == null) {
			code = HttpStatus.BAD_REQUEST.value();
		} else {
			microServerService.updateLogo(account, file);
		}
		response.getWriter().print("<script>parent.onFileUploadFinished(" + code + ")</script>");
	}

	@PostMapping(value = "/push")
	public @ResponseBody BaseResult push(Message message) {

		message.setSender(message.getReceiver());
		message.setAction(Constants.MessageAction.ACTION_201);
		microServerMessagePusher.push(message);

		return BaseResult.make();
	}

	@DeleteMapping(value = "/{account}")
	public @ResponseBody BaseResult delete(@PathVariable String account) {
		microServerService.delete(account);
		return BaseResult.make();
	}
}
