package cn.acheng1314.youdao;

import acheng1314.cn.util.okhttp.HttpMethod;
import acheng1314.cn.util.okhttp.OkUtil;
import acheng1314.cn.util.okhttp.utils.FileUtil;
import cn.acheng1314.youdao.enums.YoudaoEnum;
import cn.acheng1314.youdao.model.*;
import cn.acheng1314.youdao.utils.MD5Util;
import cn.acheng1314.youdao.utils.SHA256Util;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Response;
import sun.misc.IOUtils;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
public class YouDaoServer {

    private static final String YOUDAO_URL_UPLOAD = "https://openapi.youdao.com/file_trans/upload";

    private static final String YOUDAO_URL_QUERY = "https://openapi.youdao.com/file_trans/query";

    private static final String YOUDAO_URL_DOWNLOAD = "https://openapi.youdao.com/file_trans/download";

    /**
     * 文本翻译成文本
     *
     * @param request
     * @return
     */
    public static String textToText(YouDaoTTRequest request) {
        String url = String.format("%s%s", request.getHost(), YoudaoEnum.translate.getType());
        String curtime = String.valueOf(System.currentTimeMillis() / 1000);
        String salt = String.valueOf(System.currentTimeMillis());
        String src = request.getAppKey() + truncate(request.getText()) + salt + curtime + request.getSubscriptionKey(); // 加密前的原文
        String sign = SHA256Util.getDigestSHA256(src);
        return OkUtil.instance(url)
                .method(HttpMethod.POST)
                .params("from", request.getSourcesLanguageCode())
                .params("to", request.getTargetLanguageCode())
                .params("signType", "v3")
                .params("curtime", curtime)
                .params("appKey", request.getAppKey())
                .params("q", request.getText())
                .params("salt", salt)
                .params("sign", sign)
                .execute();
    }

    /**
     * 文本翻译成音频
     *
     * @param request
     * @return
     */
    public static byte[] textToVoice(YouDaoTTSRequest request) {
        try {
            String text = request.getText();
            // 随机数
            String salt = String.valueOf(System.currentTimeMillis());
            String sign = MD5Util.md5(request.getAppKey() + text + salt + request.getSubscriptionKey());
            Response response = OkUtil.instance(String.format("%s%s", request.getHost(), YoudaoEnum.tts.getType()))
                    .method(HttpMethod.POST)
                    .params("q", text)
                    .params("langType", request.getLanguageCode())
                    .params("appKey", request.getAppKey())
                    .params("salt", salt)
                    .params("sign", sign.toUpperCase())
                    .params("format", "mp3")
                    .params("voice", request.getGender().toString())
                    .executeResponse();
            if (null == response) return null;
            String header = response.headers().get("Content-Type");
            if ("audio/mp3".equals(header)) return response.body().bytes();
            //如果响应是wav
            if ("audio/x-wav".equals(header)) return response.body().bytes();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }


    /**
     * 音频翻译成文本(Http)
     *
     * @param request
     * @return
     */
    public static String voiceToText(YouDaoASRRequest request) {
        String url = String.format("%s%s", request.getHost(), YoudaoEnum.asr.getType());
        String curtime = String.valueOf(System.currentTimeMillis() / 1000);
        String salt = UUID.randomUUID().toString();
        String src = request.getAppKey() + truncate(request.getVoice()) + salt + curtime + request.getSubscriptionKey();
        String sign = SHA256Util.getDigestSHA256(src);
        return OkUtil.instance(url)
                .method(HttpMethod.POST)
                .params("q", request.getVoice())
                .params("langType", request.getLanguageCode())
                .params("appKey", request.getAppKey())
                .params("salt", salt)
                .params("curtime", curtime)
                .params("sign", sign)
                .params("signType", "v2")
                .params("format", "wav")
                .params("rate", "16000")
                .params("channel", "1")
                .params("type", "1")
                .execute();
    }


    /**
     * 图片文字识别
     *
     * @param host
     * @param request
     * @return
     */
    public static String imageToText(String host, YouDaoOCRRequest request) {
        String url = String.format("%s%s", host, YoudaoEnum.ocr.getType());
        String curtime = String.valueOf(System.currentTimeMillis() / 1000);
        // 随机数
        String salt = UUID.randomUUID().toString() + System.currentTimeMillis();
        String src = request.getAppKey() + truncate(request.getImg()) + salt + curtime + request.getSubscriptionKey();
        String sign = SHA256Util.getDigestSHA256(src);
        return OkUtil.instance(url)
                .method(HttpMethod.POST)
                .params("img", request.getImg())
                .params("langType", "auto")
                .params("detectType", "10012")
                .params("imageType", "1")
                .params("appKey", request.getAppKey())
                .params("salt", salt)
                .params("docType", "json")
                .params("signType", "v3")
                .params("sign", sign)
                .params("curtime", curtime)
                .params("angle", "1")
                .execute();
    }

    public static String uploadFile(YouDaoFileUploadRequest request) {
        String uploadUrl = String.format("%s%s", request.getHost(), YoudaoEnum.file_upload.getType());
        Map<String,Object> params = new HashMap<String,Object>();
        String salt = String.valueOf(System.currentTimeMillis());
        String curtime = String.valueOf(System.currentTimeMillis() / 1000);
        String signStr = request.getAppKey() + truncate(request.getFile()) + salt + curtime + request.getAppSecret();
        String sign = SHA256Util.getDigestSHA256(signStr);
        params.put("q", request.getFile());
        params.put("fileName", request.getFileName());
        params.put("fileType", request.getFileType());
        params.put("langFrom", request.getLangFrom());
        params.put("langTo", request.getLangTo());
        params.put("appKey", request.getAppKey());
        params.put("salt", salt);
        params.put("curtime", curtime);
        params.put("sign", sign);
        params.put("docType", "json");
        params.put("signType", "v3");
        String result = OkUtil.instance(uploadUrl).method(HttpMethod.POST).params(params).execute();
        /** 处理结果 */
        System.out.println(result);
        return result;
    }

    public static String query(YouDaoFileQueryRequest request){
        String uploadUrl = String.format("%s%s", request.getHost(), YoudaoEnum.file_query.getType());
        Map<String,Object> params = new HashMap<>();
        String salt = String.valueOf(System.currentTimeMillis());
        String curtime = String.valueOf(System.currentTimeMillis() / 1000);
        String signStr = request.getAppKey() + truncate(request.getFlownumber()) + salt + curtime + request.getAppSecret();
        String sign = SHA256Util.getDigestSHA256(signStr);
        params.put("flownumber", request.getFlownumber());
        params.put("appKey", request.getAppKey());
        params.put("salt", salt);
        params.put("curtime", curtime);
        params.put("sign", sign);
        params.put("docType", "json");
        params.put("signType", "v3");
        String result = OkUtil.instance(uploadUrl).method(HttpMethod.POST).params(params).execute();
        /** 处理结果 */
        System.out.println(result);
        return result;
    }

    public static byte[] download(YouDaoFileQueryRequest request) throws IOException {
        String downloadUrl = String.format("%s%s", request.getHost(), YoudaoEnum.file_download.getType());
        Map<String,Object> params = new HashMap<>();
        String salt = String.valueOf(System.currentTimeMillis());
        String curtime = String.valueOf(System.currentTimeMillis() / 1000);
        String signStr = request.getAppKey() + truncate(request.getFlownumber()) + salt + curtime + request.getAppSecret();
        String sign = getDigest(signStr);
        params.put("flownumber", request.getFlownumber());
        params.put("downloadFileType", "文件下载类型");
        params.put("appKey", request.getAppKey());
        params.put("salt", salt);
        params.put("curtime", curtime);
        params.put("sign", sign);
        params.put("docType", "json");
        params.put("signType", "v3");
        InputStream inputStream = OkUtil.instance(downloadUrl).params(params).executeStream();
        if (null == inputStream){
            return null;
        }
        return IOUtils.readNBytes(inputStream, 4096);
    }

    /**
     * 生成加密字段
     */
    public static String getDigest(String string) {
        if (string == null) {
            return null;
        }
        char hexDigits[] = {'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F'};
        byte[] btInput = string.getBytes(StandardCharsets.UTF_8);
        try {
            MessageDigest mdInst = MessageDigest.getInstance("SHA-256");
            mdInst.update(btInput);
            byte[] md = mdInst.digest();
            int j = md.length;
            char str[] = new char[j * 2];
            int k = 0;
            for (byte byte0 : md) {
                str[k++] = hexDigits[byte0 >>> 4 & 0xf];
                str[k++] = hexDigits[byte0 & 0xf];
            }
            return new String(str);
        } catch (NoSuchAlgorithmException e) {
            return null;
        }
    }


    @SneakyThrows
    public static void main(String[] args) {
        String host = "https://openapi.youdao.com";
        String appKey = "2287e609cbca8b0a";
        String subKey = "ZmBPtM529Juhb9bPxkok6U82vkK5OGXH";
//        System.out.println(textToText(YouDaoTTRequest.builder()
//                .host(host)
//                .text("你好")
//                .appKey(appKey)
//                .subscriptionKey(subKey)
//                .sourcesLanguageCode("zh-CHS")
//                .targetLanguageCode("en")
//                .build()));

//        System.out.println(voiceToText(YouDaoASRRequest.builder()
//                .host(host)
//                .appKey(appKey)
//                .languageCode("zh-CHS")
//                .subscriptionKey(subKey)
//                .voice(Base64.getEncoder().encodeToString(FileUtil.file2byte("/Users/x-tan/Desktop/你好.wav")))
//                .build()));

//        byte[] bytes = textToVoice(YouDaoTTSRequest.builder()
//                .host(host)
//                .gender(0)
//                .appKey(appKey)
//                .languageCode("zh-CHS")
//                .subscriptionKey(subKey)
//                .text("你好")
//                .build());
//        FileUtil.bytes2File(bytes, "/Users/x-tan/Desktop/你好.mp3");
//
//        String s = uploadFile(YouDaoFileUploadRequest.builder()
//                .appKey(appKey)
//                .appSecret(subKey)
//                .host(host)
//                .fileName("测试文件.doc")
//                .fileType("doc")
//                .langFrom("zh-CHS")
//                .langTo("en")
//                .file(FileUtil.file2Base64("/Users/apple/Desktop/这是一个测试文件.doc"))
//                .build());

//      {"statusString":"已完成","errorCode":"0","status":4}
//        String query = query(YouDaoFileQueryRequest.builder()
//                .host(host)
//                .appKey(appKey)
//                .appSecret(subKey)
//                .flownumber("4188785259854009855AE9A3E0E9C1AC")
//                .build());

//        download(YouDaoFileQueryRequest.builder()
//                .host(host)
//                .appKey(appKey)
//                .appSecret(subKey)
//                .flownumber("4188785259854009855AE9A3E0E9C1AC")
//                .build());

    }


    private static String truncate(String q) {
        if (q == null) {
            return null;
        }
        int len = q.length();
        return len <= 20 ? q : (q.substring(0, 10) + len + q.substring(len - 10, len));
    }
}
