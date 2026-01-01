package cn.acheng1314.niu;

import acheng1314.cn.util.okhttp.HttpMethod;
import acheng1314.cn.util.okhttp.OkUtil;
import cn.acheng1314.niu.model.NiuAddWordsRequest;
import cn.acheng1314.niu.model.NiuTTRequest;
import cn.acheng1314.niu.model.WordsResponse;
import cn.acheng1314.niu.model.response.NiuTTResponse;
import cn.acheng1314.niu.socket.NiuTransWebSocketQueue;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;


/**
 * 小牛翻译工具类
 */
@Slf4j
public class NiuServer {

    /**
     * 文本翻译(ws)
     *
     * @param request
     * @return
     */
    public static NiuTTResponse textToTextByWs(NiuTTRequest request) {
        return NiuTransWebSocketQueue.INSTANCE
                .getWebSocket(request.getHost())
                .invoke(request);
    }

    /**
     * 文本翻译
     *
     * @param request
     * @return
     */
    public static String textToText(NiuTTRequest request) {
        String url = String.format("%s%s", request.getHost(), "/NiuTransServer/translation");
        log.info("NIU -> [TT] -> finally Host：{}",url);
        return OkUtil.instance(url)
                .method(HttpMethod.POST)
                .params("apikey", request.getApiKey())
                .params("from", request.getSourcesLanguageCode())
                .params("to", request.getTargetLanguageCode())
                .params("src_text", request.getText())
                .execute();
    }

    public static void main(String[] args) {
        String s = textToText(NiuTTRequest.builder()
                .apiKey("7173e4167302b6dc7d20db276d204e48")
                .host("http://api.niutrans.com")
                .sourcesLanguageCode("zh")
                .targetLanguageCode("en")
                .text("我是谭鑫。")
                .build());
        System.out.println(JSON.toJSONString(s));
    }

    /**
     * 添加文本翻译术语词典
     *
     * @param request 请求参数
     * @return 返回添加结果
     */
    public static WordsResponse addWords(NiuAddWordsRequest request) {
        String execute = OkUtil.instance("https://apis.niutrans.com/NiuTransServerDict/addDictionary")
                .method(HttpMethod.POST)
                .params("apikey", request.getApiKey())
                .params("fromText", request.getSourcesLanguageCode())
                .params("toText", request.getTargetLanguageCode())
                .params("srcText", request.getSourceText())
                .params("tgtText", request.getTargetText())
                .execute();
        if (StringUtils.isBlank(execute)) {
            return WordsResponse.builder()
                    .account(request.getApiKey())
                    .status(Boolean.FALSE)
                    .msg("接口无响应")
                    .build();
        }
        JSONObject jsonObject = JSON.parseObject(execute);
        return WordsResponse.builder()
                .account(request.getApiKey())
                .id(jsonObject.getString("id"))
                .msg(jsonObject.getString("msg"))
                .status(jsonObject.getBoolean("flag"))
                .build();
    }


    public static WordsResponse delWords(String apiKey, String id) {
        String execute = OkUtil.instance("https://apis.niutrans.com/NiuTransServerDict/delDictionary")
                .method(HttpMethod.POST)
                .params("apikey", apiKey)
                .params("id", id)
                .execute();
        if (StringUtils.isBlank(execute)) {
            return WordsResponse.builder()
                    .account(apiKey)
                    .status(Boolean.FALSE)
                    .msg("接口无响应")
                    .build();
        }
        JSONObject jsonObject = JSON.parseObject(execute);
        return WordsResponse.builder()
                .account(apiKey)
                .msg(jsonObject.getString("msg"))
                .status(jsonObject.getBoolean("flag"))
                .build();
    }

//    /**
//     * 并行流测试
//     * @param args
//     */
//    public static void main(String[] args) {
//        long timeMillis = System.currentTimeMillis();
//        System.out.println(timeMillis);
//        Stream.iterate(0, i-> i++).limit(10).parallel().forEach(i -> {
//            String tag = SnowFlake.nextId() + "";
//            System.out.println(JSON.toJSONString(textToTextByWs(NiuTTRequest.builder()
//                    .requestId(tag)
//                    .apiKey("4c120d98b380599a50cb35357d24f6e8")
//                    .host("ws://xiaoniuhttp.yunjivip.cn/ws")
//                    .sourcesLanguageCode("zh")
//                    .targetLanguageCode("en")
//                    .text("我是谭鑫。")
//                    .build())));
//        });
//        System.out.println(System.currentTimeMillis() - timeMillis);
//
//        WordsResponse wordsResponse = addWords(NiuAddWordsRequest.builder()
//                .apiKey("4c120d98b380599a50cb35357d24f6e8")
//                .sourcesLanguageCode("zh")
//                .targetLanguageCode("en")
//                .sourceText("你好")
//                .targetText("hello")
//                .build());
//        System.out.println(JSON.toJSONString(wordsResponse));
//    }
}
