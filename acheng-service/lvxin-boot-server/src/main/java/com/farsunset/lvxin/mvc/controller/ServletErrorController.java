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
package com.farsunset.lvxin.mvc.controller;

import com.farsunset.lvxin.model.dto.BaseResult;
import com.farsunset.lvxin.util.Constants;
import com.farsunset.lvxin.util.JSONUtils;
import org.apache.commons.fileupload.servlet.ServletFileUpload;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.NoHandlerFoundException;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Objects;

/**
 * 公共http错误信息处理
 */
@Controller
@RequestMapping(value = "/http")
public class ServletErrorController {

	private final Logger LOGGER = LoggerFactory.getLogger(ServletErrorController.class);

	@RequestMapping(value = "/400")
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public String handleError400(HttpServletRequest request, HttpServletResponse response) throws IOException {
		if (isApiRequest(request)) {
			BaseResult result = new BaseResult();
			result.setCode(HttpStatus.BAD_REQUEST.value());
			result.setMessage(HttpStatus.BAD_REQUEST.getReasonPhrase());
			response.getWriter().write(JSONUtils.toJSONString(result));
			return null;
		}
		return "error/400";
	}

	@RequestMapping(value = "/401")
	@ResponseStatus(HttpStatus.UNAUTHORIZED)
	public @ResponseBody BaseResult handleError401() {
		BaseResult result = new BaseResult();
		result.setCode(HttpStatus.UNAUTHORIZED.value());
		result.setMessage(HttpStatus.UNAUTHORIZED.getReasonPhrase());
		return result;
	}

	@RequestMapping(value = "/403")
	@ResponseStatus(HttpStatus.OK)
	public void handleError403(HttpServletRequest request,HttpServletResponse response) throws IOException {

		if (ServletFileUpload.isMultipartContent(request)){
			response.getWriter().print("<script>parent.onFileUploadFinished(" + HttpStatus.FORBIDDEN.value() + ");</script>");
			return;
		}

		BaseResult result = new BaseResult();
		result.setCode(HttpStatus.FORBIDDEN.value());
		result.setMessage(HttpStatus.FORBIDDEN.getReasonPhrase());
		response.setHeader("Content-type","application/json");
		response.getWriter().write(JSONUtils.toJSONString(result));
	}

	@RequestMapping(value = "/404")
	@ExceptionHandler(NoHandlerFoundException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	public String handleError404(HttpServletRequest request, HttpServletResponse response) throws IOException {
		if (isApiRequest(request)) {
			BaseResult result = new BaseResult();
			result.setCode(HttpStatus.NOT_FOUND.value());
			result.setMessage(HttpStatus.NOT_FOUND.getReasonPhrase());
			response.getWriter().write(JSONUtils.toJSONString(result));
			return null;
		}
		return "error/404";
	}


	@RequestMapping(value = "/405")
	@ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
	@ExceptionHandler(HttpRequestMethodNotSupportedException.class)
	public @ResponseBody BaseResult handleError405() {
		BaseResult result = new BaseResult();
		result.setCode(HttpStatus.METHOD_NOT_ALLOWED.value());
		result.setMessage(HttpStatus.METHOD_NOT_ALLOWED.getReasonPhrase());
		return result;
	}

	@RequestMapping(value = "/413")
	@ResponseStatus(HttpStatus.PAYLOAD_TOO_LARGE)
	public void handleError413(HttpServletRequest request, HttpServletResponse response) throws IOException {
		if (isApiRequest(request)) {
			BaseResult result = new BaseResult();
			result.setCode(HttpStatus.PAYLOAD_TOO_LARGE.value());
			result.setMessage(HttpStatus.PAYLOAD_TOO_LARGE.getReasonPhrase());
			response.getWriter().write(JSONUtils.toJSONString(result));
			return;
		}
		response.getWriter().print("<script>parent.onFileUploadFinished(" + HttpStatus.PAYLOAD_TOO_LARGE.value() + ");</script>");
	}

	@RequestMapping(value = "/500")
	@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
	@ExceptionHandler(Exception.class)
	public String handleError500(HttpServletRequest request, HttpServletResponse response,Exception exception) throws IOException {

		LOGGER.error(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(),exception);

		if (isApiRequest(request)) {
			BaseResult result = new BaseResult();
			result.setCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
			result.setMessage(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase());
			response.getWriter().write(JSONUtils.toJSONString(result));
			return null;
		}
		return "error/500";
	}

	private boolean isApiRequest(HttpServletRequest request) {
		Object source = request.getSession().getAttribute(Constants.REQ_PATH_HEADER);
		return Objects.equals(source, Constants.REQ_PATH_API);
	}

}
