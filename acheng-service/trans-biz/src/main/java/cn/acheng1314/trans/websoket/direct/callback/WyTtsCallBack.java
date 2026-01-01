package cn.acheng1314.trans.websoket.direct.callback;

import acheng1314.cn.enums.AudioFormatEnum;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.dto.ws.v5.TTSControlDTO;
import cn.acheng1314.trans.enums.ActionEnum;
import cn.acheng1314.trans.enums.TtsReturnDataTypeEnum;
import cn.acheng1314.trans.websoket.v5.binary.model.BinaryRequest;
import cn.acheng1314.trans.websoket.v5.component.RequestCacheModelV5;
import cn.acheng1314.trans.websoket.direct.cache.WangYouCache;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class WyTtsCallBack {

    @Autowired
    private WangYouCache wangYouCache;

    public void callback(boolean success, String seq, String msg, String data) {
        RequestCacheModelV5 cacheModel = wangYouCache.getRequestCacheModel(seq);
        Session session = cacheModel.getSession();
        BinaryRequest request = wangYouCache.getRequest(seq);
        TTSControlDTO dto = JSONObject.parseObject(cacheModel.getModel(), TTSControlDTO.class);
        dto.setReturnDataType(TtsReturnDataTypeEnum.URL.name());
        dto.setAudioFormat(AudioFormatEnum.MP3.getValue());
        if (!ActionEnum.tts.equals(request.getAction())) dto.setStep(ActionEnum.tts.name().toUpperCase());
        dto.setFlag(null);
        dto.setEncrypt(null);
        if (data != null) {
            //获取请求参数
            dto.setData(data);
            dto.setCode(HttpStatus.OK.value());
        } else {
            dto.setCode(1003);
            dto.setMsg("音频合成失败");
        }
        log.info("网优 -> TTS回传数据 -> {}", JSON.toJSONString(dto));
        cacheModel.getSession().sendText(dto.toJSONString());
        wangYouCache.invalidate(seq);
    }
}
