/*
 * Copyright 2013-2019 Xia Jun(3979434@qq.com).
 * <p>
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * <p>
 * http://www.apache.org/licenses/LICENSE-2.0
 * <p>
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 * <p>
 * **************************************************************************************
 * *
 * Website : http://www.farsunset.com                           *
 * *
 * **************************************************************************************
 */
package com.farsunset.lvxin.service.impl;

import com.aliyun.oss.OSSClient;
import com.aliyun.oss.common.auth.CredentialsProvider;
import com.aliyun.oss.common.auth.DefaultCredentialProvider;
import com.farsunset.lvxin.service.FileManagerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;
import java.net.URL;
import java.util.Date;

/*
 * 文件存储在阿里云OSS的策略下 文件管理实现
 *
 */
@Service("ossFileManagerService")
public class OssFileManagerServiceImpl implements FileManagerService {

    private final Logger LOGGER = LoggerFactory.getLogger(OssFileManagerServiceImpl.class);

    @Value("${aliyun.oss.endpoint}")
    private String endpoint;

    @Value("${aliyun.oss.accessid}")
    private String accessId;

    @Value("${aliyun.oss.accesskey}")
    private String accessKey;

    @Value("${aliyun.oss.bucket}")
    private String bucket;

    private CredentialsProvider provider;

    @PostConstruct
    public void init(){
        provider = new DefaultCredentialProvider(accessId,accessKey);
    }

    @Override
    public void upload(MultipartFile file, String dir, String key) {
        OSSClient client = new OSSClient(endpoint, provider, null);
        try {
            client.putObject(bucket, dir + "/" + key, file.getInputStream());
        } catch(Exception e) {
            LOGGER.error("upload aliyun oss file error",e);
        }
        client.shutdown();
    }

    @Override
    public Resource get(String dir, String key) {

        OSSClient client = new OSSClient(endpoint, provider, null);

        /*
         有效期10分钟
         */
        Date expiration = new Date(System.currentTimeMillis() + 60 * 100 * 1000);

        URL url = client.generatePresignedUrl(bucket,dir + "/" + key,expiration);

        client.shutdown();

        return new UrlResource(url);
    }

    @Override
    public void delete(String dir, String key) {
        CredentialsProvider provider = new DefaultCredentialProvider(accessId,accessKey);
        OSSClient client = new OSSClient(endpoint, provider, null);
        client.deleteObject(bucket, dir + "/" + key);
        client.shutdown();
    }

    @Override
    public String getBaseBucketPath() {
        return null;
    }

}
