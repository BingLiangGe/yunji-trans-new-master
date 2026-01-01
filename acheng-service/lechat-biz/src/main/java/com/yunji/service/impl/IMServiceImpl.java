package com.yunji.service.impl;

import java.util.*;

import com.yunji.dto.*;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson.JSONObject;
import com.yunji.common.base.BaseService;
import com.yunji.common.exception.BindApiException;
import com.yunji.config.NetEaseConfig;
import com.yunji.service.IMService;
import com.yunji.utils.HttpResult;
import com.yunji.utils.HttpUtil;
import com.yunji.utils.JsonUtils;
import com.yunji.utils.NeteaseCheckSumUtil;
import com.yunji.vo.ImCommonVo;
import com.yunji.vo.ImRegVo;
import com.yunji.vo.ImUserCardVo;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class IMServiceImpl extends BaseService implements IMService {
    @Autowired
    private NetEaseConfig netEaseConfig;

    @Override
    public ImRegVo registerImUser(String id) {
        HttpResult httpResult = null;
        String authUrl = "https://api.netease.im/nimserver/user/create.action";

        try {
            httpResult = HttpUtil.getInstance().post(authUrl, "utf-8", this.buildParams(id), this.buildHeaderParams());
            if (httpResult.getOK()) {
                String content = httpResult.getContent();
                log.info("content=" + content);
                ImRegVo imPo = JSONObject.parseObject(content, ImRegVo.class);

                return imPo;

            } else {
                log.info("返回状态不对=" + httpResult.getStateCode());
                throw new BindApiException(httpResult.getStateCode(), "网易云失败");
            }


        } catch (Exception e) {

            // TODO Auto-generated catch block
            e.printStackTrace();
            throw new BindApiException(httpResult.getStateCode(), "网易云失败");
        }

    }

    @Override
    public ImRegVo registerImUser(ImUserDto dto) {
        String url = "https://api.netease.im/nimserver/user/create.action";
        HttpResult httpResult = null;
        //网易云代码
        try {
            //	String authUrl =dto.getUrl();
            // 设置请求的参数
            Map<String, String> map = JsonUtils.obj2map(dto);

            httpResult = HttpUtil.getInstance().post(url, "utf-8", map, this.buildHeaderParams());
            if (httpResult.getOK()) {
                String content = httpResult.getContent();
                log.info("content=" + content);
                ImRegVo imPo = JSONObject.parseObject(content, ImRegVo.class);
                return imPo;
            } else {
                log.info("返回状态不对=" + httpResult.getStateCode());
                throw new BindApiException(httpResult.getStateCode(), "网易云失败");
            }

        } catch (Exception e) {
            e.printStackTrace();
            log.error(e.getMessage());
            throw new BindApiException(httpResult.getStateCode(), "网易云失败");
        }

    }

    private Map<String, String> buildParams(String deviceId) {
        Map<String, String> params = new HashMap<String, String>();
        params.put("accid", deviceId);

        return params;
    }

    private Map<String, String> buildHeaderParams() {
        Map<String, String> params = new HashMap<String, String>();
        String nonce = UUID.randomUUID().toString();
        String curTime = String.valueOf((new Date()).getTime() / 1000L);
        String checkSum = NeteaseCheckSumUtil.getCheckSum(netEaseConfig.getImAppSecret(), nonce, curTime);//参考 计算CheckSum的java代码
        //String checkSum = NeteaseCheckSumUtil.getCheckSum("e89ebd6becb8", nonce, curTime);//参考 计算CheckSum的java代码

        // 设置请求的header
        params.put("AppKey", netEaseConfig.getImAppkey());
        //params.put("AppKey", "da1cead6b429b748c612523300a35680");
        params.put("Nonce", nonce);
        params.put("CurTime", curTime);
        params.put("CheckSum", checkSum);
        params.put("Content-Type", "application/x-www-form-urlencoded;charset=utf-8");
        return params;
    }

    @Override
    public ImCommonVo updateImUserToken(ImUserTokenUpdateDto dto) {
        HttpResult httpResult = null;
        //网易云代码
        try {
            String authUrl = dto.getUrl();// netEaseConfig.getImCreateActionUrl();
            // 设置请求的参数

            Map<String, String> map = JsonUtils.obj2map(dto);

            httpResult = HttpUtil.getInstance().post(authUrl, "utf-8", map, this.buildHeaderParams());
            if (httpResult.getOK()) {
                String content = httpResult.getContent();
                log.info("content=" + content);
                ImCommonVo common = JSONObject.parseObject(content, ImCommonVo.class);

                return common;

            } else {
                log.info("返回状态不对=" + httpResult.getStateCode());
                throw new BindApiException(httpResult.getStateCode(), "网易云失败");
            }

        } catch (Exception e) {
            e.printStackTrace();
            log.error(e.getMessage());
            throw new BindApiException(httpResult.getStateCode(), "网易云失败");
        }

    }

    @Override
    public ImRegVo resetImUserToken(String accid) {
        String url = "https://api.netease.im/nimserver/user/refreshToken.action";

        HttpResult httpResult = null;

        try {

            httpResult = HttpUtil.getInstance().post(url, "utf-8", this.buildParams(accid), this.buildHeaderParams());
            if (httpResult.getOK()) {
                String content = httpResult.getContent();
                log.info("content=" + content);
                ImRegVo imPo = JSONObject.parseObject(content, ImRegVo.class);

                return imPo;

            } else {
                log.info("返回状态不对=" + httpResult.getStateCode());
                throw new BindApiException(httpResult.getStateCode(), "网易云失败");
            }


        } catch (Exception e) {
            e.printStackTrace();
            log.error(e.getMessage());
            throw new BindApiException(httpResult.getStateCode(), "网易云失败");
        }

    }

    @Override
    public ImCommonVo blockUser(ImUserBlockDto dto) {
        HttpResult httpResult = null;
        //网易云代码
        try {
            String authUrl = dto.getUrl();// netEaseConfig.getImCreateActionUrl();
            // 设置请求的参数

            Map<String, String> map = JsonUtils.obj2map(dto);

            httpResult = HttpUtil.getInstance().post(authUrl, "utf-8", map, this.buildHeaderParams());
            if (httpResult.getOK()) {
                String content = httpResult.getContent();
                log.info("content=" + content);
                ImCommonVo common = JSONObject.parseObject(content, ImCommonVo.class);

                return common;

            } else {
                log.info("返回状态不对=" + httpResult.getStateCode());
                throw new BindApiException(httpResult.getStateCode(), "网易云失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error(e.getMessage());
            throw new BindApiException(httpResult.getStateCode(), "网易云失败");
        }

    }

    @Override
    public ImCommonVo unblockUser(String accid) {

        String url = "https://api.netease.im/nimserver/user/unblock.action";
        HttpResult httpResult = null;
        //网易云代码
        try {

            // 设置请求的参数


            httpResult = HttpUtil.getInstance().post(url, "utf-8", this.buildParams(accid), this.buildHeaderParams());
            if (httpResult.getOK()) {
                String content = httpResult.getContent();
                log.info("content=" + content);
                ImCommonVo common = JSONObject.parseObject(content, ImCommonVo.class);

                return common;

            } else {
                log.info("返回状态不对=" + httpResult.getStateCode());
                throw new BindApiException(httpResult.getStateCode(), "网易云失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error(e.getMessage());
            throw new BindApiException(httpResult.getStateCode(), "网易云失败");
        }

    }

    @Override
    public ImCommonVo updateUserCard(ImUserDto dto) {
        String url = "https://api.netease.im/nimserver/user/updateUinfo.action";
        HttpResult httpResult = null;
        //网易云代码
        try {

            // 设置请求的参数

            Map<String, String> map = JsonUtils.obj2map(dto);

            httpResult = HttpUtil.getInstance().post(url, "utf-8", map, this.buildHeaderParams());
            if (httpResult.getOK()) {
                String content = httpResult.getContent();
                log.info("content=" + content);
                ImCommonVo common = JSONObject.parseObject(content, ImCommonVo.class);

                return common;

            } else {
                log.info("返回状态不对=" + httpResult.getStateCode());
                throw new BindApiException(httpResult.getStateCode(), "网易云失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error(e.getMessage());
            throw new BindApiException(httpResult.getStateCode(), "网易云失败");
        }

    }

    @Override
    public ImUserCardVo getUserCard(String accids) {
        String url = "https://api.netease.im/nimserver/user/getUinfos.action";
        HttpResult httpResult = null;
        //网易云代码
        try {

            // 设置请求的参数

            Map<String, String> map = new HashMap<String, String>();
            map.put("accids", accids);
            /*
             * 用户帐号（例如：JSONArray对应的accid串，如：["zhangsan"]，如果解析出错，会报414）（一次查询最多为200）
             * */
            httpResult = HttpUtil.getInstance().post(url, "utf-8", map, this.buildHeaderParams());
            if (httpResult.getOK()) {
                String content = httpResult.getContent();
                log.info("content=" + content);
                ImUserCardVo common = JSONObject.parseObject(content, ImUserCardVo.class);

                return common;

            } else {
                log.info("返回状态不对=" + httpResult.getStateCode());
                throw new BindApiException(httpResult.getStateCode(), "网易云失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error(e.getMessage());
            throw new BindApiException(httpResult.getStateCode(), "网易云失败");
        }

    }

    @Override
    public boolean sendMessage(ImSendMessageDto request) {
        String SEND_MESSAGE_URL = "https://api.netease.im/nimserver/msg/sendMsg.action";
        //网易云代码
        try {
            // 设置请求的参数
            Map<String, String> map = new HashMap<String, String>();
            JSONObject json = new JSONObject();
            json.put("msg", request.getBody());
            map.put("body", json.toJSONString());
            map.put("from", request.getFromAccId());
            map.put("to", request.getToId());
            map.put("type", request.getType().getValue());
            map.put("ope", request.getOpe().getValue());
            HttpResult httpResult = HttpUtil.getInstance().post(SEND_MESSAGE_URL, "utf-8", map, this.buildHeaderParams());
            if (httpResult.getOK()) {
                String content = httpResult.getContent();
                log.info("content={}", content);
                JSONObject result = JSONObject.parseObject(content);
                if ("200".equals(result.getString("code"))) return true;
            } else {
                log.info("返回状态不对=" + httpResult.getStateCode());
                throw new BindApiException(httpResult.getStateCode(), "网易云失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean sendAttachMessage(ImSendAttachMessageDto request) {
        String SEND_MESSAGE_URL = "https://api.netease.im/nimserver/msg/sendAttachMsg.action";
        //网易云代码
        try {
            // 设置请求的参数
            Map<String, String> map = new HashMap<String, String>();
            request.getBody().put("type", request.getTopic());
            map.put("attach", request.getBody().toJSONString());
            map.put("from", request.getFromAccId());
            map.put("to", request.getToId());
            map.put("msgtype", request.getMsgType().getValue());
            System.err.println(request.getBody().toJSONString());
            HttpResult httpResult = HttpUtil.getInstance().post(SEND_MESSAGE_URL, "utf-8", map, this.buildHeaderParams());
            if (httpResult.getOK()) {
                String content = httpResult.getContent();
                log.info("content={}", content);
                JSONObject result = JSONObject.parseObject(content);
                if ("200".equals(result.getString("code"))) return true;
            } else {
                log.info("返回状态不对=" + httpResult.getStateCode());
                throw new BindApiException(httpResult.getStateCode(), "网易云失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public static void main(String[] args) {
        IMServiceImpl service = new IMServiceImpl();
        System.out.println(service.sendAttachMessage(ImSendAttachMessageDto.builder()
                .fromAccId("695599184207675392")
                .toId("695595819067244544")
                .body(ImSendAttachMessageDto.successBody())
                .msgType(ImSendAttachMessageDto.MsgType.POINT_TO_POINT)
                .topic(ImSendAttachMessageDto.Topic.TYPE_ADD_FRIEND)
                .build()));
    }
}
