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
package com.farsunset.lvxin.cim.handler;

import com.farsunset.cim.sdk.server.constant.CIMConstant;
import com.farsunset.cim.sdk.server.handler.CIMRequestHandler;
import com.farsunset.cim.sdk.server.model.CIMSession;
import com.farsunset.cim.sdk.server.model.Message;
import com.farsunset.cim.sdk.server.model.ReplyBody;
import com.farsunset.cim.sdk.server.model.SentBody;
import com.farsunset.lvxin.cim.push.DefaultMessagePusher;
import com.farsunset.lvxin.service.AccessTokenService;
import com.farsunset.lvxin.service.CIMSessionService;
import com.farsunset.lvxin.util.Constants;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 客户长连接 账户绑定实现
 */
@Component
public class BindHandler implements CIMRequestHandler {

    @Value("#{'${server.host}'.trim()}")
    private String host;

    @Resource
    private CIMSessionService cimSessionService;

    @Resource
    private DefaultMessagePusher defaultMessagePusher;

    @Autowired
    private AccessTokenService accessTokenService;

    @Override
    public void process(CIMSession newSession, SentBody body) {

        ReplyBody reply = new ReplyBody();
        reply.setKey(body.getKey());
        reply.setCode(HttpStatus.OK.value());
        reply.setTimestamp(System.currentTimeMillis());
        try {
            String token = body.get("token");

            /*
             * 直接拒绝无token的接口调用请求或者token没有查询到对应的链接用户
             */
            if (StringUtils.isBlank(token) || accessTokenService.get(token) == null) {
                newSession.setAttribute(CIMConstant.KEY_QUIETLY_CLOSE, true);
                newSession.closeOnFlush();
                reply = null;
                return;
            }

            String account = body.get("account");
            newSession.setAccount(account);
            newSession.setDeviceId(body.get("deviceId"));
            newSession.setHost(host);
            newSession.setChannel(body.get("channel"));
            newSession.setDeviceModel(body.get("device"));
            newSession.setClientVersion(body.get("appVersion"));
            newSession.setSystemVersion(body.get("osVersion"));
            newSession.setBindTime(System.currentTimeMillis());
            /*
             * 由于客户端断线服务端可能会无法获知的情况，客户端重连时，需要关闭旧的连接
             */
            CIMSession oldSession = cimSessionService.get(account);

            /*
             * 如果是账号已经在另一台终端登录。则让另一个终端下线
             */

            if (oldSession != null && fromOtherDevice(newSession, oldSession) && oldSession.isConnected()) {
                sendForceOfflineMessage(oldSession, account, newSession.getDeviceModel());
            }

            /*
             * 有可能是同一个设备重复连接，则关闭旧的链接，这种情况一般是客户端断网，联网又重新链接上来，之前的旧链接没有来得及通过心跳机制关闭，在这里手动关闭
             * 条件1，连接来自是同一个设备
             * 条件2.2个连接都是同一台服务器
             */

            if (oldSession != null && !fromOtherDevice(newSession, oldSession) && Objects.equals(oldSession.getHost(), host)) {
                closeQuietly(oldSession);
            }

            cimSessionService.save(newSession);

        } catch (Exception e) {
            e.printStackTrace();
            reply.setCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            reply.setMessage(e.getMessage());
        }

        newSession.write(reply);
    }


    private boolean fromOtherDevice(CIMSession oldSession, CIMSession newSession) {

        return !Objects.equals(oldSession.getDeviceId(), newSession.getDeviceId());
    }

    private void sendForceOfflineMessage(CIMSession oldSession, String account, String deviceModel) {

        Message msg = new Message();
        msg.setAction(CIMConstant.MessageAction.ACTION_OFFLINE);
        msg.setReceiver(account);
        msg.setSender(Constants.SYSTEM);
        msg.setContent(deviceModel);
        defaultMessagePusher.push(msg, oldSession);

        closeQuietly(oldSession);

    }

    /**
     * 不同设备同一账号登录时关闭旧的连接
     */

    private void closeQuietly(CIMSession oldSession) {

        if (oldSession.isConnected() && Objects.equals(host, oldSession.getHost())) {
            oldSession.setAttribute(CIMConstant.KEY_QUIETLY_CLOSE, true);
            oldSession.closeOnFlush();
        }
    }

}
