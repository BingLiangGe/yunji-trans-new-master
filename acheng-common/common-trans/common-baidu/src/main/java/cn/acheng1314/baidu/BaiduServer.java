package cn.acheng1314.baidu;

import acheng1314.cn.util.Pcm2Wav;
import acheng1314.cn.util.SnowFlake;
import acheng1314.cn.util.okhttp.HttpMethod;
import acheng1314.cn.util.okhttp.OkUtil;
import acheng1314.cn.util.okhttp.utils.FileUtil;
import cn.acheng1314.baidu.enums.AsrFileType;
import cn.acheng1314.baidu.enums.AudioRateEnum;
import cn.acheng1314.baidu.model.BaiDuTTRequest;
import cn.acheng1314.baidu.model.BaiDuTTSRequest;
import cn.acheng1314.baidu.utils.MD5;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import lombok.SneakyThrows;
import okhttp3.Response;
import okhttp3.ResponseBody;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.*;

public class BaiduServer {

    /**
     * 百度TTS获取token
     *
     * @param host      认证地址
     * @param apiKey    应用key
     * @param secretKey 应用秘钥
     * @return
     */
    public static String token(String host, String apiKey, String secretKey) {
        String execute = OkUtil.instance(host)
                .method(HttpMethod.POST)
                .params("grant_type", "client_credentials")
                .params("client_id", apiKey)
                .params("client_secret", secretKey)
                .execute();
        JSONObject jsonObject = JSONObject.parseObject(execute);
        return jsonObject.getString("access_token");
    }

    /**
     * 文本翻译成文本
     *
     * @param request
     * @return
     */
    public static String textToText(BaiDuTTRequest request) {
        String url = request.getHost() + "/api/trans/vip/translate";
        // 随机数
        String salt = String.valueOf(System.currentTimeMillis());
        // 签名
        String src = request.getAppId() + request.getText() + salt + request.getSecurityKey(); // 加密前的原文
        return OkUtil.instance(url)
                .method(HttpMethod.POST)
                .params("q", request.getText())
                .params("from", request.getSourcesLanguageCode())
                .params("to", request.getTargetLanguageCode())
                .params("appid", request.getAppId())
                .params("salt", salt)
                .params("sign", MD5.MD5Encode(src))
                .execute();
    }

    /**
     * 文本翻译成语音
     *
     * @param request
     * @return
     */
    public static byte[] textToVoice(BaiDuTTSRequest request) {
        try {
            Response response = OkUtil.instance(request.getHost())
                    .method(HttpMethod.POST)
                    .params("lan", request.getLanguageCode())
                    .params("ctp", 1)//客户端类型，web端固定为1
                    .params("cuid", UUID.randomUUID().toString())
                    .params("tok", request.getToken())
                    .params("tex", request.getText())
                    .params("per", request.getPer())
                    .params("aue", request.getAue())//描述请看传入的实体类
                    .executeResponse();
            if (null == response) return null;
            String header = response.headers().get("Content-Type");
            if (header.contains("audio")) return response.body().bytes();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 百度 asr拾音，pcm上传，16000的采样率
     *
     * @param cuid         请求唯一标志
     * @param token        百度开发者后台调用，生成的access_token
     * @param languageCode 语言识别模型id，默认1537（普通话 输入法模型），dev_pid参数见本节开头的表格 等同于语言码
     * @param body         pcm文件内容
     * @return 识别结果的字符串
     */
    public static String voiceToText(String host, String token, String cuid, String languageCode, AsrFileType fileType, byte[] body) {
        String url = String.format("%s?cuid=%s&token=%s&dev_pid=%s", host, cuid, token, languageCode);
        return OkUtil.instance(url)
                .method(HttpMethod.POST)
                .body(body)
                .contentType(String.format("%s;%s", fileType.getFormat(), AudioRateEnum.RATE16000.getRate()))
                .execute();
    }


    /**
     * 百度 asr拾音，pcm上传，16000的采样率
     *
     * @param cuid  请求唯一标志
     * @param token 百度开发者后台调用，生成的access_token
     * @param body  pcm文件内容
     * @return 识别结果的字符串
     */
    public static String voiceToTextFast(String url, String token, String cuid, AsrFileType fileType, byte[] body) {
        return OkUtil.instance(url)
                .method(HttpMethod.POST)
                .params("format", fileType.getFormat())
                .params("rate", 16000)
                .params("channel", 1)
                .params("cuid", cuid)
                .params("token", token)
                .params("dev_pid", "80001")
                .params("speech", JSON.toJSONString(body))
                .params("len", body.length)
                .jsonPost()
                .contentType(String.format("%s;%s", fileType.getFormat(), AudioRateEnum.RATE16000.getRate()))
                .execute();
    }

    /**
     * 异步转写任务创建
     *
     * @return
     */
    public static String asyncTransferCreateTask(String host, String voiceUrl, String languageCode, String fileType) {
        return OkUtil.instance(host.concat("/create"))
                .method(HttpMethod.POST)
                .params("speech_url", voiceUrl)
                .params("format", fileType)//文件类型 ["mp3", "wav", "pcm"] 音频大小不超过100MB，单声道，采样率16000与8000固定值、，编码16bit位深
                .params("pid", languageCode)
                .params("rate", 16000)
                .jsonPost()
                .execute();
    }

    /**
     * 异步转写任务查询
     *
     * @return
     */
    public static String asyncTransferCreateTask(String host, List<String> taskIds) {
        return OkUtil.instance(host.concat("/query"))
                .method(HttpMethod.POST)
                .params("task_ids", taskIds)
                .jsonPost()
                .execute();
    }


    @SneakyThrows
    public static void main(String[] args) {
//        System.out.println(voiceToTextFast(
//                "https://vop.baidu.com/pro_api",
//                token("https://openapi.baidu.com/oauth/2.0/token", "dGZ0121ZarOXmxvBgTo2SIaL", "7hbxpizamqpxG6H2WR2fFOEUGioMknVZ"),
//                String.format("baidu-asr-%s", SnowFlake.nextId()),
//                AsrFileType.WAV,
//                FileUtil.file2byte("/Users/x-tan/Desktop/test.wav")
//        ));
        //testTextToText();
        //testToken();
        //testTextToVoice();
//        System.out.println(voiceToText("http://vop.baidu.com/server_api"
//                , token("https://openapi.baidu.com/oauth/2.0/token", "YVNt8PY0r5nxVPCGMTc90uB8", "uZ7B5Mj9Hg8BDCshwB6B5fRZmQCKMWXy")
//                , String.format("baidu-asr-%s", SnowFlake.nextId())
//                , "1537"
//                , AsrFileType.WAV
//                , FileUtil.file2byte("/Users/x-tan/Desktop/test.wav")));
        testTextToVoice();
    }

    @SneakyThrows
    private static void testTextToVoice() {
        String str = "大威天龙，世尊地藏，阿弥陀佛。 妖精的佛珠？ 妖已经收了，灵气仍凝聚不散，难道他真的在菩萨脚下受过佛荫？ 难道我错收了妖？ 不会的！ 不会的" +
                "小学的喇叭大声播报：“请注意，三年级六班李子明同学，你妈妈给拿了两瓶旺仔牛奶，要给你……”" +
                "身后的小同学，满眼羡慕地说：“哇，你的妈妈好爱你哦！”" +
                "李子明激动又自豪，眼泪摇摇欲坠，飞扑到妈妈怀里，亲了一口牛奶罐，说：“母亲，母亲，我好爱您！”她母亲突然大吃一惊，忙问：“你是？”" +
                "后来得知，他妈提前喝了一瓶忘崽牛奶。中新网大连7月23日电 (记者 杨毅)大连市人民政府新闻办公室23日上午召开新闻发布会，通报该市新增确诊病例最新情况。" +
                "大连市政府副秘书长罗卫星在发布会上表示，将从当日起对大连湾地区16万人、金普新区马桥子街道工业团地社区2万人、西岗区工人村社区近1万人进行核酸检测，并且对所有可能流动传播疫情的区域进行拉网式全覆盖核酸检测。" +
                "7月22日，大连市出现1例新冠肺炎本地确诊病例。在对其密切接触者进行流调排查过程中，又发现了2个病例和12个无症状感染者。(完)" +
                "浙江杭州近日发生一起蹊跷的失踪案：杭州市江干区三堡北苑小区53岁女子来惠利失踪多日。截至7月22日，她已经失踪18天。警方及其家人四处寻找无果。" +
                "针对网传一则“失踪女子被找到且其丈夫被控制”的警情通报，7月23日上午，杭州市公安局江干分局一位工作人员告诉澎湃新闻（www.thepaper.cn），前述网传警方通报是假的，“至于通报内容真不真实，我不清楚，但这个通报我们是没有发过的。”具体案情通报将会通过江干公安分局官方微博@平安江干发布。" +
                "前述网传通报称，7月7日14时49分，杭州市公安局江干区分局接群众报警：辖区某小区一名来姓女子于7月5日凌晨失踪。接警后，当地警方立即成立专案组，抽调刑事领域专家骨干全力开展侦查。经走访调查、现场勘查、痕迹检验，案件取得重大突破，犯罪嫌疑人许某某（男，55岁，杭州籍，系失踪女子丈夫）有重大作案嫌疑，现已被警方依法控制。目前，案件仍在全力侦办中，公安机关会根据案情进展，及时做好信息公布。" +
                "网传通报落款为杭州市公安局江干区分局，日期为2020年7月23日。" +
                "稍早前，津云报道称失联18天的来女士已找到，警方后半夜在三堡北苑小区小区化粪池里发现其尸体。对此，江干公安分局政治处相关负责人回复澎湃新闻，系谣言，具体案情以通报为准。" +
                "新浪娱乐讯 近日，热播电视剧《三十而已》中江疏影[微博]饰演的角色王漫妮与剧中人物梁正贤展开了一段浪漫的恋情。但随后有网友觉得梁正贤甜言蜜语广撒网，而王漫妮就像他渔网里的一条鱼，纷纷调侃他是海王，“梁正贤是海王吗”也登上热搜。23日上午，江疏影在微博疑惑发问：“海王是什么？” 随后网友纷纷为她解释，并直呼“姐姐快跑，别上钩！”" +
                "澎湃新闻此前报道，全国青少年科技创新大赛中有一位学生连续3年获奖，且获奖成果横跨物理学、计算机存算一体和人工智能。这位来自西南大学附属中学的学生段某严因其获奖成果与西南大学人工智能学院院长段书凯一专利高度相似，引发了外界对两人关系的关注。近日，澎湃新闻记者通过段书凯博士学位论文证实，两人确为父子。" +
                "7月22日，澎湃新闻（www.thepaper.cn）记者找到段书凯的重庆大学博士学位论文《高维和时滞混沌系统的理论研究及电路实现》在该论文的致谢中，段书凯提到，“特别感谢我的妻子王丽丹博士和我刚满三岁的儿子段X严。”论文时间为2006年10月。" +
                "王丽丹重庆大学博士学位论文《多卷混沌发生器的设计、电路实现与应用》中的致谢部分。" +
                "针对段某严连获三年青创赛奖且一等奖作品与段书凯专利高度相似，7月22日下午，澎湃新闻（www.thepaper.cn）致电中国科协青少年科技中心，询问中国科协是否开展了相关调查。" +
                "中国科协青少年科技中心一位工作人员表示，“对于公众关注的相关问题，我们正在开展相关工作，将及时通报有关进展的情况。”如果存在参赛造假将如何处理？该工作人员表示，“我们会继续关注这个事情。”" +
                "在西南大学人工智能学院的官网上，对人工智能学院领导班子的介绍显示：段书凯除了分管学院发展规划、学科建设、科学研究、人事人才、国内合作交流等工作外，还分管“师德师风”。";
        //度小宇=1，度小美=0，度逍遥=3，度丫丫=4} | 精品音库: {度博文=106，度小童=110，度小萌=111，度米朵=103，度小娇=5
        String token = token("https://openapi.baidu.com/oauth/2.0/token", "YVNt8PY0r5nxVPCGMTc90uB8", "uZ7B5Mj9Hg8BDCshwB6B5fRZmQCKMWXy");

        BaiDuTTSRequest zh = BaiDuTTSRequest.builder()
                .host("http://tsn.baidu.com/text2audio")
                .languageCode("zh")
                .text(str)
                .token(token)
                .per(1)
                .aue(6)
                .build();
    }

    private static void testTextToText() {
        BaiDuTTRequest request = BaiDuTTRequest.builder()
                .appId("20161125000032711")
                .securityKey("6sRkYWCUcZ9zckzhzaeu")
                .sourcesLanguageCode("zh")
                .targetLanguageCode("en")
                .text("我是中国人")
                .host("http://api.fanyi.baidu.com")
                .build();
        String result = BaiduServer.textToText(request);
        System.err.println(result);
    }

    private static void testToken() {
        System.err.println(token("https://openapi.baidu.com/oauth/2.0/token", "YVNt8PY0r5nxVPCGMTc90uB8", "uZ7B5Mj9Hg8BDCshwB6B5fRZmQCKMWXy"));
    }
}
