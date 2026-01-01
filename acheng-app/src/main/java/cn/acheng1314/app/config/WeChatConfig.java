package cn.acheng1314.app.config;

import acheng1314.cn.exceptions.BusinessException;
import acheng1314.cn.util.okhttp.HttpMethod;
import acheng1314.cn.util.okhttp.OkUtil;
import cn.acheng1314.app.vo.WeChatRefreshResponse;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

@Slf4j
public class WeChatConfig {

    private static final String URL = "https://api.weixin.qq.com";

    public static WeChatRefreshResponse refreshToken(String appId, String refreshToken){
        log.info("刷新微信token, refreshToken:{}", refreshToken);
        Map<String, Object> params = new HashMap<>();
        params.put("appid", appId);
        params.put("grant_type", "refresh_token");
        params.put("refresh_token", refreshToken);
        String response = OkUtil.instance(URL.concat("/sns/oauth2/refresh_token")).params(params).method(HttpMethod.GET).execute();
        JSONObject responseObj = JSONObject.parseObject(response);
        if (null == responseObj){
            throw new BusinessException("微信刷新token失败");
        }
        if (responseObj.containsKey("errcode")){
            log.info("刷新微信token失败，返回:{}", response);
            throw new BusinessException("微信刷新token失败");
        }
        WeChatRefreshResponse weChatRefreshResponse = new WeChatRefreshResponse();
        weChatRefreshResponse.setAccessToken(responseObj.getString("access_token"));
        weChatRefreshResponse.setExpiresIn(responseObj.getInteger("expires_in"));
        weChatRefreshResponse.setRefreshToken(responseObj.getString("refresh_token"));
        weChatRefreshResponse.setOpenId(responseObj.getString("openid"));
        return weChatRefreshResponse;
    }
}
