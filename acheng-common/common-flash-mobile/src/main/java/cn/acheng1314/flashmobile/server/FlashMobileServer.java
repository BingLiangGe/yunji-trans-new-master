package cn.acheng1314.flashmobile.server;

import acheng1314.cn.util.okhttp.HttpMethod;
import acheng1314.cn.util.okhttp.OkUtil;
import cn.acheng1314.flashmobile.model.FlashMobileRequest;
import cn.acheng1314.flashmobile.model.FlashMobileResponse;
import cn.acheng1314.flashmobile.utils.AESUtils;
import cn.acheng1314.flashmobile.utils.MD5;
import cn.acheng1314.flashmobile.utils.SignUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

/**
 * 闪验
 */
@Slf4j
public class FlashMobileServer {

    /**
     * 一键登录
     */
    public static FlashMobileResponse check(FlashMobileRequest request){
        Map<String, Object> params = new HashMap<>();
        params.put("token", request.getToken());
        params.put("appId", request.getAppId());
        params.put("encryptType", "0");
        params.put("sign", SignUtils.getSign(params, request.getAppKey()));
        String execute = OkUtil.instance(request.getFlashLoginUrl()).params(params).method(HttpMethod.POST).execute();
        JSONObject jsonObject = JSONObject.parseObject(execute);
        String code = jsonObject.getString("code");     //返回码 200000为成功
        String message = jsonObject.getString("message");//返回消息
        Integer chargeStatus = jsonObject.getInteger("chargeStatus"); //是否收费
        if (!"200000".equals(code)) {
            log.info("一键认证失败, 请求token：{}, code：{}, message：{}", request.getToken(), code, message);
            return FlashMobileResponse.builder().success(false).message(message).build();
        }
        String dataStr = jsonObject.getString("data");
        JSONObject dataObj = JSONObject.parseObject(dataStr);
        String mobile = dataObj.getString("mobileName");
        String tradeNo = dataObj.getString("tradeNo");//交易流水号
        String key = MD5.getMD5Code(request.getAppKey());
        try {
            mobile = AESUtils.decrypt(mobile, key.substring(0, 16), key.substring(16));
        } catch (Exception e) {
            log.info("一键认证失败，手机号解密错误, token{}", request.getToken());
            return FlashMobileResponse.builder().success(false).message(message).build();
        }
        log.info("一键认证成功,请求token{}, 返回手机号{}", request.getToken(), mobile);
        return FlashMobileResponse.builder().success(true).chargeStatus(chargeStatus).message(message).tradeNo(tradeNo).mobile(mobile).build();
    }

    public static void main(String[] args) {
        FlashMobileRequest flashMobileRequest = new FlashMobileRequest();
        flashMobileRequest.setAppId("OhS5sFSk");
        flashMobileRequest.setAppKey("nzRBoEH7");
        flashMobileRequest.setFlashLoginUrl("https://api.253.com/open/flashsdk/mobile-query");
        flashMobileRequest.setToken("A1-EvmZJ-IuaZEzAmfnXB7JLTSGDLghvGIHAPF5RmB-cPX6RsgnlvEXiD2UpDPW1ee7jGrSzjhIYK17jkuUh3YKJFiPd4qWzHtQSkmf3Hj5twYuf6pCJXwrSIeYtcS99J_XpuvcorWylbD9npKcHkGaIsXOeuLQgk9KBwMqdpWv1khRKAhTLtYsWA-l8IhF-VkmO9-cbV6gatj4CADYmvkWaWx19Ccg3OpLsVCEORvxetQ");
        FlashMobileResponse check = check(flashMobileRequest);
        System.out.println(JSONObject.toJSONString(check));
    }
}
