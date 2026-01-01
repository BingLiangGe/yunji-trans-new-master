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

import com.farsunset.lvxin.service.FileManagerService;
import com.farsunset.lvxin.util.Constants;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.system.ApplicationHome;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;

/**
 * 文件存储在本地文件夹的策略下 文件管理实现
 */
@Service("localFileManagerService")
public class LocalFileManagerServiceImpl implements FileManagerService {
	private final Logger LOGGER = LoggerFactory.getLogger(LocalFileManagerServiceImpl.class);

	@Override
	public void delete(String bucket, String key) {
		if (StringUtils.isNotBlank(bucket) && StringUtils.isNotBlank(key)) {
			String path = getBaseBucketPath() + "/" + bucket;
			File targetFile = new File(path, key);
			FileUtils.deleteQuietly(targetFile);

			LOGGER.info("file delete:" + bucket + "/" + key);
		}

	}

	@Override
	public void upload(MultipartFile file, String bucket, String key) {

		String path = getBaseBucketPath() + "/" + bucket;
		File desFile = new File(path, key);
		FileUtils.deleteQuietly(desFile);
		try {
			file.transferTo(desFile);
		} catch (Exception e) {
			LOGGER.error("upload local file error",e);
		}
	}


	File getBucket(String bucket) {
		return  new File(getBaseBucketPath(),bucket);
	}

	@Override
	public Resource get(String bucket, String key) {
		File destFile = new File(getBucket(bucket), key);
		return destFile.exists() ? new FileSystemResource(destFile) : null;
	}

	@Override
	public String getBaseBucketPath() {
		return new File(getBaseJarPath(), Constants.LOCAL_BUCKET).getAbsolutePath();
	}

	private File getBaseJarPath() {
		ApplicationHome home = new ApplicationHome(getClass());
		
		if (home.getSource() != null) {
			
			return home.getSource().getParentFile();
		}
		
		return home.getDir();
	}
}
