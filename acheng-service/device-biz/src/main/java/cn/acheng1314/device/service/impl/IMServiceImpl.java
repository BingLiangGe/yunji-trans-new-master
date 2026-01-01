package cn.acheng1314.device.service.impl;

import acheng1314.cn.exceptions.ValidFailedException;
import acheng1314.cn.util.okhttp.HttpMethod;
import acheng1314.cn.util.okhttp.OkUtil;
import cn.acheng1314.device.config.NetEaseConfig;
import cn.acheng1314.device.service.IMService;
import cn.acheng1314.device.utils.NeteaseCheckSumUtil;
import cn.acheng1314.device.vo.ImResponse;
import com.alibaba.fastjson.JSONObject;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * im服务
 */
@Service
@Slf4j
public class IMServiceImpl implements IMService {

    @Autowired
    private NetEaseConfig netEaseConfig;

    /**
     * 注册im有户
     *
     * @param id
     * @return
     */
    @SneakyThrows
    @Override
    public ImResponse registerImUser(String id) {
        String result = OkUtil.instance(netEaseConfig.getImCreateActionUrl())
                .method(HttpMethod.POST)
                .headers(this.buildHeaderParams())
                .params("accid", id)
                .execute();

        if (StringUtils.isBlank(result)) {
            throw new ValidFailedException("注册IM账号失败");
        }

        return JSONObject.parseObject(result, ImResponse.class);
    }

    @SneakyThrows
    @Override
    public ImResponse refreshToken(String accId) {
        String execute = OkUtil.instance(netEaseConfig.getImRefreshTokenUrl())
                .method(HttpMethod.POST)
                .headers(this.buildHeaderParams())
                .contentType("application/x-www-form-urlencoded;charset=utf-8")
                .params("accid", accId)
                .execute();

        if (StringUtils.isBlank(execute)) {
            throw new ValidFailedException("边检服务 -> IM获取token，获取token失败！");
        }
        return JSONObject.parseObject(execute, ImResponse.class);
    }

    private Map<String, String> buildHeaderParams() {
        Map<String, String> params = new HashMap<String, String>();

        String nonce = UUID.randomUUID().toString();
        String curTime = String.valueOf((new Date()).getTime() / 1000L);
        //参考 计算CheckSum的java代码
        String checkSum = NeteaseCheckSumUtil.getCheckSum(netEaseConfig.getImAppSecret(), nonce, curTime);

        // 设置请求的header
        params.put("AppKey", netEaseConfig.getImAppkey());
        params.put("Nonce", nonce);
        params.put("CurTime", curTime);
        params.put("CheckSum", checkSum);
        params.put("Content-Type", "application/x-www-form-urlencoded;charset=utf-8");
        return params;
    }

    public static void main(String[] args) {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("accid", "112041805000139");
        String nonce = UUID.randomUUID().toString();
        String curTime = String.valueOf((new Date()).getTime() / 1000L);
        //参考 计算CheckSum的java代码
        String checkSum = NeteaseCheckSumUtil.getCheckSum("8f851752e61d", nonce, curTime);

        // 设置请求的header
        Map<String, String> headers = new HashMap<String, String>();
        headers.put("AppKey", "49aae6ce1c738c1d80aab6e5c09a1a7a");
        headers.put("Nonce", nonce);
        headers.put("CurTime", curTime);
        headers.put("CheckSum", checkSum);
        headers.put("Content-Type", "application/x-www-form-urlencoded;charset=utf-8");
        String execute = OkUtil.instance("https://api.netease.im/nimserver/user/refreshToken.action")
                .params(params)
                .headers(headers)
                .method(HttpMethod.POST)
                .execute();
        System.out.println(execute);
    }


}
