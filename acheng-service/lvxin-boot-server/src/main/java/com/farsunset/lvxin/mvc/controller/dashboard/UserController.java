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

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.region.dto.GetRegionDTO;
import cn.acheng1314.region.entity.Region;
import cn.acheng1314.region.feign.RemoteRegionApi;
import com.farsunset.lvxin.exception.EmptyExcelFileException;
import com.farsunset.lvxin.exception.IllegalNullArgumentException;
import com.farsunset.lvxin.model.User;
import com.farsunset.lvxin.model.dto.BaseResult;
import com.farsunset.lvxin.mvc.annotation.PageNumber;
import com.farsunset.lvxin.service.OrganizationService;
import com.farsunset.lvxin.service.UserService;
import com.farsunset.lvxin.util.Constants;
import com.farsunset.lvxin.util.TabSuffixUtils;
import com.farsunset.lvxin.util.TemplateTools;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.DigestUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Controller
@RequestMapping("/dashboard/user")
public class UserController {

    @Resource
    private UserService userService;

    @Resource
    private OrganizationService organizationService;

    @Autowired
    private RemoteRegionApi regionApi;

    @GetMapping(value = "/list")
    public String list(User user, @PageNumber int currentPage, Model model) {

        Pageable pageable = PageRequest.of(currentPage, Constants.PAGE_SIZE);
        Page<User> page = userService.queryPage(user, pageable);
        model.addAttribute("page", page);
        model.addAttribute("user", user);
        return "dashboard/user/manage";

    }

    @PostMapping(value = "")
    public @ResponseBody
    BaseResult add(User user) {

        if (null == user.getCode() && !organizationService.isExist(user.getCode())) {
            return BaseResult.make(HttpStatus.NOT_FOUND.value());
        }

        if (userService.isExist(user.getAccount())) {
            return BaseResult.make(HttpStatus.CONFLICT.value());
        }

        user.setPassword(DigestUtils.md5DigestAsHex(Constants.DEF_PASSWORD.getBytes(StandardCharsets.UTF_8)));
        user.setTbSuffix(TabSuffixUtils.getTbSuffix());
        userService.save(user);

        return BaseResult.make();
    }

    @PatchMapping(value = "")
    public @ResponseBody
    BaseResult update(User user) {

        if (null == user.getCode() && !organizationService.isExist(user.getCode())) {
            return BaseResult.make(HttpStatus.NOT_FOUND.value());
        }
        ResponseWrap<Region> regionWrap = regionApi.getRegion(new GetRegionDTO(user.getCode()));
        User target = userService.get(user.getAccount());
        target.setName(user.getName());
        target.setEmail(user.getEmail());
        target.setTelephone(user.getTelephone());
        target.setGender(user.getGender());
        target.setCode(user.getCode());
        target.setIsCompany(regionWrap.getData().getIsCompany());
        target.setCanAddAll(regionWrap.getData().getCanAddAll());
        userService.update(target);
        return BaseResult.make();
    }

    @PatchMapping(value = "/password")
    public @ResponseBody
    BaseResult resetPassword(String account) {
        User target = userService.get(account);
        target.setPassword(DigestUtils.md5DigestAsHex(Constants.DEF_PASSWORD.getBytes(StandardCharsets.UTF_8)));
        userService.updateQuietly(target);

        return BaseResult.make();
    }

    @PatchMapping(value = "/state")
    public @ResponseBody
    BaseResult toggleState(String account, String state) {
        userService.updateState(account, state);
        return BaseResult.make();
    }

    @DeleteMapping(value = "/{account}")
    public @ResponseBody
    BaseResult delete(@PathVariable String account) {
        userService.delete(account);
        return BaseResult.make();
    }

    @PostMapping(value = "/import")
    public void importExcel(MultipartFile excelFile, HttpServletResponse response) throws IOException {

        int code = 200;
        try {
            List<User> list = TemplateTools.parseUserList(excelFile);
            userService.saveAll(list);

        } catch (IOException | IndexOutOfBoundsException error) {
            code = 10011;
        } catch (IllegalNullArgumentException error) {
            code = 10012;
        } catch (EmptyExcelFileException error) {
            code = 10010;
        } catch (DataAccessException error) {
            code = 10013;
        }
        response.setContentType("text/html;charset=UTF-8");
        response.getWriter().print("<script>parent.onFileUploadFinished(" + code + ");</script>");
    }
}
