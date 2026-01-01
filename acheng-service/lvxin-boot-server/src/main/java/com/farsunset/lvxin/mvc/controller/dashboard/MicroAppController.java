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

import com.farsunset.lvxin.model.MicroApp;
import com.farsunset.lvxin.model.dto.BaseResult;
import com.farsunset.lvxin.mvc.annotation.PageNumber;
import com.farsunset.lvxin.service.MicroAppService;
import com.farsunset.lvxin.util.Constants;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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
@RequestMapping("/dashboard/microapp")
public class MicroAppController {

	@Resource
	private MicroAppService microAppService;

	@GetMapping(value = "/list")
	public String list(MicroApp app, @PageNumber int currentPage, Model model) {
		Pageable pageable = PageRequest.of(currentPage, Constants.PAGE_SIZE, Sort.by(Sort.Order.asc("sort")));
		Page<MicroApp> page = microAppService.queryByPage(app, pageable);
		model.addAttribute("page", page);
		model.addAttribute("app", app);
		return "dashboard/microapp/manage";
	}

	@PatchMapping(value = "")
	public @ResponseBody BaseResult update(MicroApp app) {
		MicroApp target = microAppService.queryById(app.getCode());
		target.setName(app.getName());
		target.setColor(app.getColor());
		target.setUrl(app.getUrl());
		microAppService.update(target);
		return BaseResult.make();
	}

	@PostMapping(value = "")
	public @ResponseBody BaseResult save(MicroApp app) {
		if (microAppService.isExist(app.getCode())){
			return BaseResult.make(HttpStatus.CONFLICT.value());
		}
		microAppService.save(app);
		return BaseResult.make();
	}

	@DeleteMapping(value = "/{code}")
	public @ResponseBody BaseResult delete(@PathVariable String code) {
		microAppService.delete(code);
		return BaseResult.make();
	}

	@GetMapping(value = "/{code}")
	public @ResponseBody BaseResult get(@PathVariable String code)  {
		return BaseResult.makeData(microAppService.queryById(code));
	}

	@PostMapping(value = "/logo")
	public void setLogo(MultipartFile file, String code, HttpServletResponse response) throws IOException {
		int result = HttpStatus.OK.value();
		if (ImageIO.read(file.getInputStream()) == null) {
			result = HttpStatus.NOT_FOUND.value();
		} else {
			microAppService.updateLogo(code, file);
		}
		response.getWriter().print("<script>parent.onFileUploadFinished(" + result + ")</script>");
	}

}
