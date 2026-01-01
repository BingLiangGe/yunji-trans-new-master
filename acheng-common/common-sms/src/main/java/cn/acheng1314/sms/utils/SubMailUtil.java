package cn.acheng1314.sms.utils;

import acheng1314.cn.util.okhttp.HttpMethod;
import acheng1314.cn.util.okhttp.OkUtil;
import cn.acheng1314.sms.entity.SubMailInterSmsBean;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;

/**
 * 赛邮短信工具
 */
@Slf4j
public class SubMailUtil {

    /**
     * 发送国际短信，普通认证
     *
     * @param url       地址
     * @param appId
     * @param to        手机号
     * @param content   短信内容，模板填充完成后的结果
     * @param signature appKey
     * @return
     */
    public static SubMailInterSmsBean sendInternationalSms(String url, String appId, String to, String content, String signature) {
        log.info("开始发送赛邮国际短信，手机号为：{}", to);
        String result = OkUtil.instance(url)
                .method(HttpMethod.POST)
                .params("appid", appId)
                .params("to", to)
                .params("content", content)
                .params("signature", signature)
                .execute();
        log.info("结果：{}", result);

        return JSONObject.parseObject(result, SubMailInterSmsBean.class);
    }

    /**
     * 发送国内短信，普通认证
     *
     * @param url       地址
     * @param appId
     * @param to        手机号
     * @param content   短信内容，模板填充完成后的结果
     * @param signature appKey
     * @return
     */
    public static SubMailInterSmsBean sendChinaSms(String url, String appId, String to, String content, String signature) {
        log.info(content);
        log.info("开始发送赛邮国内短信，手机号为：{}", to);
        String result = OkUtil.instance(url)
                .method(HttpMethod.POST)
                .params("appid", appId)
                .params("to", to)
                .params("content", content)
                .params("signature", signature)
                .execute();
        log.info("结果：{}", result);

        return JSONObject.parseObject(result, SubMailInterSmsBean.class);
    }

    public static void main(String[] args) {
        String url = "https://api.mysubmail.com/message/send.json";
        String appId = "47851";
//        String to = "+8201023891154";
        String to = "18681564843";
        String content = "【云集智能】Your verification code : 438836. The verification code is valid within 5 minutes, do not tell to others!";
        String signature = "5e556d657f209830096577ccd417b3ad";
        sendChinaSms(url, appId, to, content, signature);

//        String jsonStr = "{\"status\":\"success\",\"send_id\":\"0a1e5d1266fa85a0ab807f012b0362d5\",\"fee\":0.73599999999999999,\"account_balance\":\"499.486\"}";
//        SubMailInterSmsBean bean = JSONObject.parseObject(jsonStr, SubMailInterSmsBean.class);
//        log.info("bean={}", bean);
    }


}
