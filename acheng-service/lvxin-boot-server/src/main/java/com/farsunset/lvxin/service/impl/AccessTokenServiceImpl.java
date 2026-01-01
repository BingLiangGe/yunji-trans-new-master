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

import com.farsunset.lvxin.service.AccessTokenService;
import com.farsunset.lvxin.template.TokenRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import javax.annotation.Resource;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Service
public class AccessTokenServiceImpl implements AccessTokenService {
    @Resource
    private TokenRedisTemplate tokenRedisTemplate;

    @Override
    public String get(String token) {
        token = String.format("leChat:accessToken:%s", token);
        return tokenRedisTemplate.get(token);
    }

    @Override
    public void delete(String token) {
        token = String.format("leChat:accessToken:%s", token);
        tokenRedisTemplate.delete(token);
    }

    @Override
    public String generate(String account) {
        String token = DigestUtils.md5DigestAsHex(UUID.nameUUIDFromBytes(account.getBytes(StandardCharsets.UTF_8)).toString().getBytes(StandardCharsets.UTF_8));
        String key = String.format("leChat:accessToken:%s", token);
        tokenRedisTemplate.save(key, account);
        return token;
    }

}
