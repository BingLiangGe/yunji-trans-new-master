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

import cn.acheng1314.region.dto.RegionPageDTO;
import com.farsunset.lvxin.exception.EmptyExcelFileException;
import com.farsunset.lvxin.exception.IllegalNullArgumentException;
import com.farsunset.lvxin.model.Organization;
import com.farsunset.lvxin.model.dto.BaseResult;
import com.farsunset.lvxin.mvc.annotation.PageNumber;
import com.farsunset.lvxin.service.OrganizationService;
import com.farsunset.lvxin.service.UserService;
import com.farsunset.lvxin.util.Constants;
import com.farsunset.lvxin.util.TemplateTools;
import org.apache.commons.lang3.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@Controller
@RequestMapping("/dashboard/organization")
public class OrganizationController {

    @Resource
    private OrganizationService organizationService;

    @Resource
    private UserService userService;

    @GetMapping(value = "/list")
    public String list(Organization org, @PageNumber int currentPage,  Model model) {
        Pageable pageable = PageRequest.of(currentPage, Constants.PAGE_SIZE, Sort.by(Sort.Order.asc("sort")));
        Page<Organization> page = organizationService.queryPage(pageable);
        model.addAttribute("page", page);
        model.addAttribute("org", org);
        return "dashboard/organization/manage";
    }

//	@PostMapping(value = "/import")
//	public void importExcel(MultipartFile excelFile, HttpServletResponse response) throws IOException {
//
//		int code = 200;
//		try {
//
//			List<Organization> list = TemplateTools.parseOrganizationList(excelFile);
//			organizationService.saveAll(list);
//		} catch (IOException | IndexOutOfBoundsException error) {
//			code = 10011;
//		} catch (IllegalNullArgumentException error) {
//			code = 10012;
//		} catch (EmptyExcelFileException error) {
//			code = 10010;
//		} catch (DataAccessException error) {
//			code = 10013;
//		}
//
//		response.setContentType("text/html;charset=UTF-8");
//		response.getWriter().print("<script>parent.onFileUploadFinished(" + code + ");</script>");
//	}

//	@PatchMapping(value = "")
//	public @ResponseBody BaseResult update(Organization org) {
//		if (StringUtils.isNotEmpty(org.getParentCode())) {
//			Organization parent = organizationService.queryByCode(org.getParentCode());
//			if (parent == null) {
//				return BaseResult.make(HttpStatus.NOT_FOUND.value());
//			}
//		}
//		organizationService.update(org);
//
//		return BaseResult.make();
//	}

//	@PostMapping(value = "")
//	public @ResponseBody BaseResult save(Organization org) {
//
//		if (StringUtils.isNotEmpty(org.getParentCode()) && !organizationService.isExist(org.getParentCode())) {
//			return BaseResult.make(HttpStatus.NOT_FOUND.value());
//		}
//
//		if (organizationService.isExist(org.getCode())) {
//			return BaseResult.make(HttpStatus.CONFLICT.value());
//		}
//
//		organizationService.add(org);
//		return BaseResult.make();
//	}

//	@DeleteMapping(value = "/{code}")
//	public @ResponseBody BaseResult delete(@PathVariable String code) {
//
//		if (!organizationService.queryChildList(code).isEmpty()) {
//			return BaseResult.make(HttpStatus.LOCKED.value());
//		}
//
//		int count = userService.countOrganizationMember(code);
//		if (count > 0) {
//			return BaseResult.make(HttpStatus.LOCKED.value());
//		}
//
//		organizationService.delete(code);
//		return BaseResult.make();
//	}

}
