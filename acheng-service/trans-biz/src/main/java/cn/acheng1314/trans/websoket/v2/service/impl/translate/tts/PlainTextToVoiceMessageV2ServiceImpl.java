package cn.acheng1314.trans.websoket.v2.service.impl.translate.tts;

import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.cache.WebSocketServerCache;
import cn.acheng1314.trans.dto.WsMessageBindDTO;
import cn.acheng1314.trans.dto.ws.BaseModel;
import cn.acheng1314.trans.dto.ws.TTSModel;
import cn.acheng1314.trans.dto.ws.TTSUrlModel;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import cn.acheng1314.trans.enums.WebSocketServerEnum;
import cn.acheng1314.trans.translation.common.model.ChannelResponseModel;
import cn.acheng1314.trans.websoket.v2.component.TranslateComponentV2;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class PlainTextToVoiceMessageV2ServiceImpl {

    @Autowired
    private TranslateComponentV2 translateComponentV2;

    @Autowired
    private WebSocketServerCache webSocketServerCache;

    public void processMessage(Session session, BaseModel baseModel, WsMessageBindDTO bindDTO, TranslatorNameEnum translator) {

        log.info("【「TTS」】请求参数 ->【「TTS」】访问用户：{},【「TTS」】请求参数「ControlDTO」：{}, 【「TTS」】请求参数「WsMessageBindDTO」:{}"
                , session.id().asLongText()
                , JSON.toJSONString(baseModel)
                , JSON.toJSONString(bindDTO));

        WebSocketServerEnum socketServerEnum = webSocketServerCache.enumEntityMap().get(baseModel.getAction());
        ChannelResponseModel tts;
        //TTS增加url返回
        if (socketServerEnum.equals(WebSocketServerEnum.tts_url)) {
            //获取消息内容
            TTSUrlModel ttsUrlModel = JSONObject.parseObject(baseModel.getData().toString(), TTSUrlModel.class);
            tts = translateComponentV2.ttsUrl(session, bindDTO, baseModel, ttsUrlModel, translator);
        } else {
            //获取消息内容
            TTSModel ttsModel = JSONObject.parseObject(baseModel.getData().toString(), TTSModel.class);
            tts = translateComponentV2.tts(session, bindDTO, baseModel, ttsModel, translator);
        }


        log.info("【「TTS」】翻译服务 ->【「TTS」】访问用户：{},【「TTS」】翻译时间：{},【「TTS」】返回音频流长度：{}", session.id().asLongText(), tts.getTime(), tts.getVoice().length);
    }

}
