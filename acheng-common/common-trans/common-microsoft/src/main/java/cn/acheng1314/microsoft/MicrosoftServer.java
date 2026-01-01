package cn.acheng1314.microsoft;

import acheng1314.cn.enums.AudioFormatEnum;
import acheng1314.cn.util.okhttp.HttpMethod;
import acheng1314.cn.util.okhttp.OkUtil;
import cn.acheng1314.microsoft.enums.MicrosoftEnum;
import cn.acheng1314.microsoft.model.MicrosoftTTRequest;
import cn.acheng1314.microsoft.model.MicrosoftTTSRequest;
import cn.acheng1314.microsoft.utils.AudioOutputFormat;
import cn.acheng1314.microsoft.utils.HttpUrlUtil;
import cn.acheng1314.microsoft.utils.XmlDom;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 微软翻译工具类
 */
@Slf4j
public class MicrosoftServer {
    /**
     * 获取token
     *
     * @param host            地址
     * @param subscriptionKey 秘钥
     * @return
     */
    public static String accessToken(String host, String subscriptionKey) {
        String url = String.format("%s%s", host, MicrosoftEnum.authentication.getType());
        return OkUtil.instance(url)
                .method(HttpMethod.POST)
                .header("Ocp-Apim-Subscription-Key", subscriptionKey)
                .execute();
    }


    /**
     * 文本翻译成文本
     *
     * @param host            访问地址
     * @param subscriptionKey 秘钥
     * @param request         业务参数
     * @return
     */
    public static String textToText(String host, String subscriptionKey, MicrosoftTTRequest request) {
        String url = String.format("%s%s", host, MicrosoftEnum.translate.getType());
        Map<String, String> params = buildParams(request.getText(), request.getSourcesLanguageCode(), request.getTargetLanguageCode());
        url = HttpUrlUtil.getUrlWithQueryString(url, params);
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("Text", request.getText());
        jsonObject.put("from", request.getSourcesLanguageCode());
        jsonObject.put("to", request.getTargetLanguageCode());
        List<JSONObject> listData = new ArrayList<>();
        listData.add(jsonObject);
        return OkUtil.instance(url)
                .method(HttpMethod.POST)
                .header("Ocp-Apim-Subscription-Key", subscriptionKey)
                .jsonPost(listData)
                .execute();
    }

    /**
     * 文本翻译成音频
     *
     * @param host        访问地址
     * @param accessToken 认证token
     * @param request     业务参数
     * @return
     */
    public static byte[] textToVoice(String host, String accessToken, MicrosoftTTSRequest request) {
        String url = String.format("%s%s", host, MicrosoftEnum.tts.getType());
        String body = XmlDom.createDom(request.getLanguageCode(), request.getGender(), request.getVoiceName(), request.getText());
        byte[] bytes = body.getBytes();
        String outputFormat = getFormat(request.getAudioFormat());
        return OkUtil.instance(url)
                .method(HttpMethod.POST)
                .contentType("application/ssml+xml")
                .header("X-Microsoft-OutputFormat", outputFormat)
                .header("Authorization", "Bearer " + accessToken)
                .header("Accept", "*/*")
                .header("content-length", String.valueOf(bytes.length))
                .body(bytes)
                .executeBytes();

    }

    private static Map<String, String> buildParams(String query, String from, String to) {
        Map<String, String> params = new HashMap<String, String>();
        params.put("from", from);
        params.put("to", to);
        params.put("api-version", "3.0");
        params.put("Text", query);
        return params;
    }

    private static String getFormat(AudioFormatEnum formatEnum){
        if (formatEnum == AudioFormatEnum.MP3) {
            return AudioOutputFormat.audio16khz128kbitratemonomp3;
        }
        return AudioOutputFormat.Riff24Khz16BitMonoPcm;
    }


    public static void main(String[] args) throws Exception {
        String q = "我是中国人";
        String from = "zh-Hans";
        String to = "en";
        String host = "https://api.cognitive.microsofttranslator.com";
        String appKey = "b17efcc71cd94e8e988be9664c5a9c7b";
        String subKey = "eceeaa4e50a74fcdaa033295d02dd6c3";
        MicrosoftTTRequest build = MicrosoftTTRequest.builder().text(q).sourcesLanguageCode(from).targetLanguageCode(to).build();
        System.out.println(textToText(host, subKey, build));
    }

}
