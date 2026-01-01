package cn.acheng1314.alefen;

import acheng1314.cn.util.Pcm2Wav;
import acheng1314.cn.util.okhttp.HttpMethod;
import acheng1314.cn.util.okhttp.OkUtil;
import acheng1314.cn.util.okhttp.utils.FileUtil;
import cn.acheng1314.alefen.enums.AleFenEnum;
import cn.acheng1314.alefen.model.AleFenASRRequest;
import cn.acheng1314.alefen.model.AleFenTTRequest;
import cn.acheng1314.alefen.model.AleFenTTSRequest;
import cn.acheng1314.alefen.model.AleFenUpTTSVoicesRequest;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

import java.io.InputStream;
import java.util.Base64;
import java.util.List;

/**
 * 请求工具类
 */
@Slf4j
public class AleFenServer {

    /**
     * 登录请求
     *
     * @param authorization 秘钥
     * @param host          请求地址
     * @return
     */
    public static String login(String authorization, String host) {
        String url = String.format("%s%s", host, AleFenEnum.login.getUri());
        return OkUtil.instance(url)
                .method(HttpMethod.GET)
                .header("Authorization", authorization)
                .header("Content-Type", "application/json")
                .execute();
    }

    /**
     * 刷新token请求
     *
     * @param accessToken
     * @param refreshToken
     * @param host
     * @return
     */
    public static String refresh(String accessToken, String refreshToken, String host) {
        String url = String.format("%s%s", host, AleFenEnum.refresh.getUri());
        return OkUtil.instance(url)
                .method(HttpMethod.GET)
                .header("x-access-token", accessToken)
                .header("x-refresh-token", refreshToken)
                .header("Content-Type", "application/json")
                .execute();
    }

    /**
     * 翻译请求
     *
     * @return
     */
    public static String textToText(AleFenTTRequest request) {
        String url = String.format("%s%s", request.getHost(), AleFenEnum.translate.getUri());
        return OkUtil.instance(url)
                .method(HttpMethod.POST)
                .header("x-access-token", request.getAccessToken())
                .header("Content-Type", "application/json")
                .params("text", request.getText())
                .params("toLang", request.getTargetLanguageCode())
                .params("fromLang", request.getSourcesLanguageCode())
                .jsonPost()
                .execute();
    }

    /**
     * 文本转语音的语言列表
     *
     * @param token
     * @param host
     * @return
     */
    public static String queryTTSLanguagesList(String token, String host) {
        String url = String.format("%s%s", host, AleFenEnum.tts_languages.getUri());
        return OkUtil.instance(url)
                .method(HttpMethod.GET)
                .header("x-access-token", token)
                .header("Content-Type", "application/json")
                .execute();
    }

    /**
     * 语音识别的语言列表
     *
     * @param token
     * @param host
     * @return
     */
    public static String queryASRLanguagesList(String token, String host) {
        String url = String.format("%s%s", host, AleFenEnum.asr_languages.getUri());
        return OkUtil.instance(url)
                .method(HttpMethod.GET)
                .header("x-access-token", token)
                .header("Content-Type", "application/json")
                .execute();
    }

    /**
     * 列出可用语音，列出指定语言的可用语音
     *
     * @param accessToken
     * @param host
     * @param languageCode
     * @return
     */
    public static String queryVoicesList(String accessToken, String languageCode, String host) {
        String url = String.format("%s%s", host, AleFenEnum.voices_list.getUri());
        return OkUtil.instance(url)
                .method(HttpMethod.GET)
                .header("x-access-token", accessToken)
                .header("Content-Type", "application/json")
                .params("lang", languageCode)
                .execute();
    }

    /**
     * 列出选定的声音
     *
     * @param accessToken
     * @param host
     * @return
     */
    public static String queryVoices(String accessToken, String host) {
        String url = String.format("%s%s", host, AleFenEnum.get_voices.getUri());
        return OkUtil.instance(url)
                .method(HttpMethod.GET)
                .header("x-access-token", accessToken)
                .header("Content-Type", "application/json")
                .execute();
    }


    @SneakyThrows
    public static void main(String[] args) {
        //AleFen登录获取token,用户名与密码进行base64编码
        String basic64 = "user13".concat(":").concat("mypass123");
        String authorization = "Basic " + Base64.getEncoder().encodeToString(basic64.getBytes());
        String access_token = JSON.parseObject(login(authorization, "https://api.alefen.com")).getString("access_token");

        //System.out.println(queryVoicesList(access_token, "de-de", "https://api.alefen.com"));
        //System.out.println(queryVoices(access_token, "https://api.alefen.com"));

//        FileUtil.bytes2File(Pcm2Wav.parse(textToVoice(AleFenTTSRequest.builder()
//                .accessToken(access_token)
//                .host("https://api.alefen.com")
//                .text("안녕하세요, 오늘 어디 가세요! 어떤 종류의 점심을 먹고 싶습니까? 배가 고파서 같이 먹자!")
//                .languageCode("ko-kr")
//                .voiceId("1")
//                .build())), "/Users/x-tan/Desktop/ko-0.wav");

        //textToText(AleFenTTRequest.builder().accessToken(access_token).host("https://api.alefen.com").text("안녕하세요, 오늘 어디 가세요! 어떤 종류의 점심을 먹고 싶습니까? 배가 고파서 같이 먹자!").sourcesLanguageCode("ko").targetLanguageCode("yue").build());

    }

    /**
     * 更新选定的声音
     *
     * @param accessToken
     * @param voices
     * @param host
     * @return
     */
    public static String updateTTSVoices(String accessToken, List<AleFenUpTTSVoicesRequest> voices, String host) {
        String url = String.format("%s%s", host, AleFenEnum.post_voices.getUri());
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("tts_voices", voices);
        return OkUtil.instance(url)
                .method(HttpMethod.POST)
                .header("x-access-token", accessToken)
                .params(jsonObject)
                .jsonPost()
                .execute();
    }

    /**
     * 文本转语音，返回文件
     *
     * @param request
     * @return
     */
    public static byte[] textToVoice(AleFenTTSRequest request) {
        String url = String.format("%s%s", request.getHost(), AleFenEnum.tts.getUri());
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("text", request.getText());
        jsonObject.put("ttsLang", request.getLanguageCode());
        jsonObject.put("voiceId", request.getVoiceId());
        return OkUtil.instance(url)
                .method(HttpMethod.POST)
                .header("x-access-token", request.getAccessToken())
                .params(jsonObject)
                .jsonPost()
                .executeBytes();
    }

    /**
     * 语音转文本
     *
     * @param request
     * @param bytes
     * @return
     */
    public static String voiceToText(AleFenASRRequest request, byte[] bytes) {
        String url = String.format("%s%s", request.getHost(), AleFenEnum.asr.getUri());
        String pcm16k = OkUtil.instance(url)
                .method(HttpMethod.POST)
                .header("x-access-token", request.getAccessToken())
                .header("Content-Type", "application/octet-stream")
                .header("x-asr-language", request.getLanguageCode())
                .header("x-asr-format", "pcm16k")
                .transferEncoding()
                .body(bytes)
                .execute();
        return pcm16k;
    }
}
