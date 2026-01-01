package com.yunji.service.impl;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson.JSONObject;
import com.yunji.common.exception.BindApiException;
import com.yunji.config.NetEaseConfig;
import com.yunji.dto.SetupBannedMessageDto;
import com.yunji.dto.SetupDonnopDto;
import com.yunji.dto.SetupMuteAvDto;
import com.yunji.service.IMSetUpService;
import com.yunji.utils.HttpResult;
import com.yunji.utils.HttpUtil;
import com.yunji.utils.JsonUtils;
import com.yunji.utils.NeteaseCheckSumUtil;
import com.yunji.vo.ImCommonVo;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class IMSetUpServiceImpl implements IMSetUpService {

    @Autowired
    private NetEaseConfig netEaseConfig;

    @Override
    public ImCommonVo setDonnop(SetupDonnopDto dto) {
        HttpResult httpResult = null;
        try {
            String authUrl = dto.getUrl();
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
    public ImCommonVo setMute(SetupBannedMessageDto dto) {
        HttpResult httpResult = null;
        try {
            // 设置请求的参数
            Map<String, String> map = JsonUtils.obj2map(dto);

            httpResult = HttpUtil.getInstance().post(dto.getUrl(), "utf-8", map, this.buildHeaderParams());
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
    public ImCommonVo setMuteAv(SetupMuteAvDto dto) {
        HttpResult httpResult = null;
        try {
            // 设置请求的参数
            Map<String, String> map = JsonUtils.obj2map(dto);
            httpResult = HttpUtil.getInstance().post(dto.getUrl(), "utf-8", map, this.buildHeaderParams());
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

    private Map<String, String> buildParams(String deviceId) {
        Map<String, String> params = new HashMap<String, String>();
        params.put("accid", deviceId);

        return params;
    }

    private Map<String, String> buildHeaderParams() {
        Map<String, String> params = new HashMap<String, String>();


        String nonce = UUID.randomUUID().toString();
        String curTime = String.valueOf((new Date()).getTime() / 1000L);
//		String checkSum = NeteaseCheckSumUtil.getCheckSum("8f851752e61d", nonce ,curTime);//参考 计算CheckSum的java代码
        // 设置请求的header
//		params.put("AppKey", "49aae6ce1c738c1d80aab6e5c09a1a7a");
        String checkSum = NeteaseCheckSumUtil.getCheckSum(netEaseConfig.getImAppSecret(), nonce, curTime);//参考 计算CheckSum的java代码
        // 设置请求的header
        params.put("AppKey", netEaseConfig.getImAppkey());
        params.put("Nonce", nonce);
        params.put("CurTime", curTime);
        params.put("CheckSum", checkSum);
        params.put("Content-Type", "application/x-www-form-urlencoded;charset=utf-8");
        return params;
    }


}
