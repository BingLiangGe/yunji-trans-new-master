package cn.acheng1314.trans.ats.wangyou;

import acheng1314.cn.exceptions.BusinessException;
import acheng1314.cn.exceptions.UnauthorizedException;
import acheng1314.cn.util.CipherUtils;
import acheng1314.cn.util.okhttp.HttpMethod;
import acheng1314.cn.util.okhttp.OkUtil;
import acheng1314.cn.model.WangYouyAuthRequest;
import cn.acheng1314.trans.ats.wangyou.model.AuthResponse;
import com.alibaba.fastjson.JSONObject;
import okhttp3.HttpUrl;
import okhttp3.WebSocket;
import org.apache.commons.codec.Charsets;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang3.StringUtils;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SignatureException;

public class WangYouUtil {

    /**
     * 创建连接
     *
     * @param appId    应用id
     * @param apiKey   应用秘钥
     * @param url      连接地址
     * @param listener ws监听器
     * @return
     */
    public static WebSocket initWs(String appId, String apiKey, String url, WangYouWebSocketListener listener) {
        long timeTag = System.currentTimeMillis();
        String md5Str = md5(appId + timeTag);
        if (StringUtils.isBlank(md5Str)) throw new BusinessException("网优构建签名异常！");
        try {
            String sign = URLEncoder.encode(hmacSHA1Encrypt(md5Str, apiKey), Charsets.UTF_8.name());
            HttpUrl httpUrl = HttpUrl.parse(url).newBuilder().
                    addQueryParameter("signa", sign).
                    addQueryParameter("ts", String.valueOf(timeTag)).
                    addQueryParameter("appid", appId).
                    build();
            URI uri = new URI(httpUrl.toString().replace("http://", "ws://").replace("https://", "wss://"));
            return OkUtil.instance(uri.toString())
                    .method(HttpMethod.WS)
                    .header("Sec-WebSocket-Version", "13")
                    .initWs(listener);
        } catch (SignatureException | URISyntaxException | UnsupportedEncodingException e) {
            throw new BusinessException("签名异常:", e);
        }
    }

    /**
     * 创建token
     *
     * @param authDevice
     * @param appId
     * @param url
     * @return
     * @throws SignatureException
     */
    public static String requestToken(WangYouyAuthRequest authDevice, String appId, String url) throws SignatureException {
        long currentTimeMillis = System.currentTimeMillis();
        String md5Param = String.format("%s%s", appId, currentTimeMillis);
        String did = authDevice.getImei();

        String encryptText = CipherUtils.small32md5(md5Param);
        String sign = hmacSHA1Encrypt(encryptText, did + "mNDkItcOog0k");
        String tokenRequest = OkUtil.instance(url)
                .method(HttpMethod.POST)
                .params("device", JSONObject.toJSONString(authDevice))
                .params("appid", appId)
                .params("ts", currentTimeMillis)
                .params("sign", URLEncoder.encode(sign))
                .params("did", did)
                .execute();
        AuthResponse mobileResponse = JSONObject.parseObject(tokenRequest, AuthResponse.class);
        if (null != mobileResponse && 0 == mobileResponse.getCode()) {
            return mobileResponse.getToken();
        } else {
            throw new UnauthorizedException("网优Token认证失败，imei：" + authDevice.getImei());
        }
    }

    /**
     * 解密返回内容
     *
     * @param imei  imei号
     * @param appId 应用id
     * @param data  第三方返回的加密数据
     * @return
     * @throws Exception
     */
    public static String decodeData(String imei, String appId, String data) throws Exception {
        data = data.replace("_", "/");
        String positionCode = "es1AWs5QynhGQW6crV";
        String md5Param = String.format("%s%s%s", imei, positionCode, appId);

        String md5Result = CipherUtils.small16md5(md5Param);
        return CipherUtils.aesDecrypt(data, md5Result);
    }


    /**
     * 获得一个字符串的MD5值
     *
     * @param input 输入的字符串
     * @return 输入字符串的MD5值
     */
    public static String md5(String input) {
        if (StringUtils.isBlank(input)) {
            return null;
        }

        try {
            // 拿到一个MD5转换器（如果想要SHA1参数换成”SHA1”）
            MessageDigest messageDigest = MessageDigest.getInstance("MD5");
            // 输入的字符串转换成字节数组
            byte[] inputByteArray = input.getBytes(StandardCharsets.UTF_8);
            // inputByteArray是输入字符串转换得到的字节数组
            messageDigest.update(inputByteArray);
            // 转换并返回结果，也是字节数组，包含16个元素
            byte[] resultByteArray = messageDigest.digest();
            // 字符数组转换成字符串返回
            return byteArrayToHex(resultByteArray);
        } catch (Exception e) {
            return null;
        }
    }

    private static final char[] hexDigits = {'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'a', 'b', 'c', 'd', 'e', 'f'};

    /**
     * 将二进制流转换成16进制的hex字符串
     *
     * @param byteArray
     * @return
     */
    private static String byteArrayToHex(byte[] byteArray) {
        char[] resultCharArray = new char[byteArray.length * 2];
        int index = 0;
        for (byte b : byteArray) {
            resultCharArray[index++] = hexDigits[b >>> 4 & 0xf];
            resultCharArray[index++] = hexDigits[b & 0xf];
        }
        return new String(resultCharArray);
    }

    /**
     * 加密数字签名（基于HMACSHA1算法）
     *
     * @param encryptText
     * @param encryptKey
     * @return
     * @throws SignatureException
     */
    public static String hmacSHA1Encrypt(String encryptText, String encryptKey) throws SignatureException {
        byte[] rawHmac = null;
        try {
            byte[] data = encryptKey.getBytes(StandardCharsets.UTF_8);
            SecretKeySpec secretKey = new SecretKeySpec(data, "HmacSHA1");
            Mac mac = Mac.getInstance("HmacSHA1");
            mac.init(secretKey);
            byte[] text = encryptText.getBytes(StandardCharsets.UTF_8);
            rawHmac = mac.doFinal(text);
        } catch (InvalidKeyException e) {
            throw new SignatureException("InvalidKeyException:" + e.getMessage());
        } catch (NoSuchAlgorithmException e) {
            throw new SignatureException("NoSuchAlgorithmException:" + e.getMessage());
        }

        return new String(Base64.encodeBase64(rawHmac));
    }
}
