package cn.acheng1314.wangyou.utils;

import acheng1314.cn.exceptions.BusinessException;
import acheng1314.cn.util.CipherUtils;
import acheng1314.cn.util.okhttp.HttpMethod;
import acheng1314.cn.util.okhttp.OkUtil;
import cn.acheng1314.wangyou.model.WYMobileAuthDevice;
import cn.acheng1314.wangyou.model.WYMobileResponse;
import com.alibaba.fastjson.JSONObject;

import java.net.URLEncoder;
import java.security.SignatureException;

public class WYMobileUtil {

    public static String requestToken(WYMobileAuthDevice authDevice, String appId, String url) throws SignatureException {
        long currentTimeMillis = System.currentTimeMillis();
        String md5Param = String.format("%s%s", appId, currentTimeMillis);
        String did = authDevice.getImei();

        String encryptText = CipherUtils.small32md5(md5Param);
        String sign = WangYouHmacSha1.hmacSHA1Encrypt(encryptText, did + "mNDkItcOog0k");
        String tokenRequest = OkUtil.instance(url)
                .method(HttpMethod.POST)
                .params("device", JSONObject.toJSONString(authDevice))
                .params("appid", appId)
                .params("ts", currentTimeMillis)
                .params("sign", URLEncoder.encode(sign))
                .params("did", did)
                .execute();
        WYMobileResponse mobileResponse = JSONObject.parseObject(tokenRequest, WYMobileResponse.class);
        if (null != mobileResponse && 0 == mobileResponse.getCode()) {
            return mobileResponse.getToken();
        } else {
            return null;
        }
    }

    public static String decodeData(String imei, String appId, String data, String token) throws Exception {
        data = data.replace("_", "/");
        String positionCode = "es1AWs5QynhGQW6crV";
        String md5Param = String.format("%s%s%s", imei, positionCode, appId);

        String md5Result = CipherUtils.small16md5(md5Param);
        return CipherUtils.aesDecrypt(data, md5Result);
    }


}
