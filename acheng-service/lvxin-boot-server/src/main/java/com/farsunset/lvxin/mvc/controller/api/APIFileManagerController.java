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
package com.farsunset.lvxin.mvc.controller.api;

import com.farsunset.lvxin.model.dto.BaseResult;
import com.farsunset.lvxin.service.FileManagerService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;

@RestController
@RequestMapping("/api/file")
public class APIFileManagerController {

	@Resource
	private FileManagerService fileManagerServiceProxy;

	@PostMapping(value = "/{bucket}/{key:.+}")
	public BaseResult upload(MultipartFile file,@PathVariable String bucket, @PathVariable String key) {
		fileManagerServiceProxy.upload(file, bucket, key);
		return BaseResult.make();
	}

	@DeleteMapping(value = "/{bucket}/{key:.+}")
	public BaseResult delete(@PathVariable String bucket, @PathVariable String key) {
		fileManagerServiceProxy.delete(bucket, key);
		return BaseResult.make();
	}

}
