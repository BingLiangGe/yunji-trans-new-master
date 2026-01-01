package cn.acheng1314.ocr.utils;

import acheng1314.cn.exceptions.NotFoundException;
import acheng1314.cn.util.okhttp.HttpMethod;
import acheng1314.cn.util.okhttp.OkUtil;
import acheng1314.cn.util.okhttp.utils.FileUtil;
import cn.acheng1314.ocr.bean.YouDaoOcrResult;
import cn.acheng1314.ocr.bean.vo.OcrLineVo;
import cn.acheng1314.ocr.bean.youdao.RegionsBean;
import com.alibaba.fastjson.JSONObject;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 有道文字识别
 */
@Slf4j
public class YouDaoOcrUtil {

    /**
     * 有道ocr工具类
     *
     * @param url        地址
     * @param appKey     appId
     * @param appSecret  app秘钥
     * @param base64Data 图片base64
     * @return
     */
    @SneakyThrows
    private static String ocr(String url, String appKey, String appSecret, String base64Data) {
        long timeInMillis = Calendar.getInstance(Locale.CHINA).getTimeInMillis();
        String salt = String.format("%s%s", UUID.randomUUID().toString(), timeInMillis);
        String sign = getDigestSha256(String.format("%s%s%s%s%s", appKey, truncate(base64Data), salt, timeInMillis / 1000, appSecret));

        String result = OkUtil.instance(url)
                .method(HttpMethod.POST)
                .contentType("application/x-www-form-urlencoded")
                .params("img", base64Data)
                .params("langType", "auto")
                .params("detectType", "10012")
                .params("imageType", 1)
                .params("appKey", appKey)
                .params("salt", salt)
                .params("sign", sign)
                .params("docType", "json")
                .params("signType", "v3")
                .params("curtime", timeInMillis / 1000)
                .params("angle", 1)
//                .params("column", "columns")    //onecolumn：按单列识别；columns：按多列识别。默认按单列识别
//                .params("rotate", "donot_rotate") //donot_rotate：不需要得到倾斜角度，rotate：得到倾斜角度。默认不需要
                .execute();

        if (StringUtils.isNotBlank(result)) {
            return result;
        }
        throw new NotFoundException("ocr识别失败！");
    }

    private static String truncate(String q) {
        if (q == null) {
            return null;
        }
        int len = q.length();
        String result;
        return len <= 20 ? q : (q.substring(0, 10) + len + q.substring(len - 10, len));
    }

    /**
     * 生成加密字段
     */
    private static String getDigestSha256(String string) {
        if (string == null) {
            return null;
        }
        char[] hexDigits = {'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F'};
        byte[] btInput = string.getBytes();
        try {
            MessageDigest mdInst = MessageDigest.getInstance("SHA-256");
            mdInst.update(btInput);
            byte[] md = mdInst.digest();
            int j = md.length;
            char[] str = new char[j * 2];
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
        String url = "https://openapi.youdao.com/ocrapi";
//        String appKey = "6dbc3205cd00e4a9";
//        String appSecret = "0gs5W9wallrDNkMSDXN475FwvLvrjrkd";


        String appKey = "2dd8e49576799825";
        String appSecret = "p93Z1jhAVEAUiQ3fTob4U5RMeVt7Y6RH";


        byte[] bytes = FileUtil.file2byte("/Users/cheng/Downloads/123.png");

        String base64Encode = Base64.getEncoder().encodeToString(bytes);

        String ocr = ocr(url, appKey, appSecret, base64Encode);
        log.info("输出 -> {}", ocr);


        log.info("输出 -> {}", JSONObject.toJSONString(ocrTexts(url, appKey, appSecret, base64Encode)));
        log.info("输出 -> {}", JSONObject.toJSONString(ocrLines(url, appKey, appSecret, base64Encode)));
    }

    /**
     * 返回带有box的文本
     *
     * @param url
     * @param appKey
     * @param appSecret
     * @param base64Data
     * @return
     */
    public static List<OcrLineVo> ocrLines(String url, String appKey, String appSecret, String base64Data) {
        return ocrLines(url, appKey, appSecret, base64Data, true);
    }

    private static List<OcrLineVo> ocrLines(String url, String appKey, String appSecret, String base64Data, boolean hasBox) {
        String ocr = ocr(url, appKey, appSecret, base64Data);
        YouDaoOcrResult ocrResult = JSONObject.parseObject(ocr, YouDaoOcrResult.class);

        if ("0".equals(ocrResult.getErrorCode())) {
            List<OcrLineVo> lines = new ArrayList<>();
            List<RegionsBean> regions = ocrResult.getResult().getRegions();
            for (RegionsBean region : regions) {
                lines.addAll(
                        region.getLines().stream()
                                .map(line -> {
                                    OcrLineVo ocrLineVo = JSONObject.parseObject(JSONObject.toJSONString(line), OcrLineVo.class);
                                    if (!hasBox) {
                                        ocrLineVo.setBoundingBox(null);
                                    }
                                    return ocrLineVo;
                                })
                                .collect(Collectors.toList())
                );
            }
            return lines;
        }
        return null;
    }


    public static List<RegionsBean> ocrAll(String url, String appKey, String appSecret, String base64Data) {
        String ocr = ocr(url, appKey, appSecret, base64Data);
        YouDaoOcrResult ocrResult = JSONObject.parseObject(ocr, YouDaoOcrResult.class);

        if ("0".equals(ocrResult.getErrorCode())) {
            return ocrResult.getResult().getRegions();
        }
        return null;
    }

    /**
     * 返回ocr识别的文本集合
     */
    public static List<OcrLineVo> ocrTexts(String url, String appKey, String appSecret, String base64Data) {
        return ocrLines(url, appKey, appSecret, base64Data, false);
    }


}
