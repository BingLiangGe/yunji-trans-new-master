package cn.acheng1314.trans.websoket.v5.service.responseSend;

import acheng1314.cn.enums.AudioFormatEnum;
import acheng1314.cn.util.SnowFlake;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.dto.TransLogDTO;
import cn.acheng1314.trans.dto.ws.v5.TTControlDTO;
import cn.acheng1314.trans.dto.ws.v5.TTSControlDTO;
import cn.acheng1314.trans.enums.ActionEnum;
import cn.acheng1314.trans.enums.DefaultChannelEnum;
import cn.acheng1314.trans.service.ItransLogService;
import cn.acheng1314.trans.websoket.v5.binary.model.BinaryRequest;
import cn.acheng1314.trans.websoket.v5.component.RequestCacheComponentV5;
import cn.acheng1314.trans.websoket.v5.component.RequestCacheModelV5;
import cn.acheng1314.trans.websoket.v5.service.ResponseSendService;
import cn.acheng1314.trans.websoket.direct.cache.WangYouCache;
import cn.acheng1314.trans.websoket.direct.impl.WyTTSServiceImpl;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class TtResponseServiceImpl implements ResponseSendService {

    @Autowired
    private RequestCacheComponentV5 requestCacheComponentV5;

    @Autowired
    private WangYouCache wangYouCache;

    @Autowired
    private WyTTSServiceImpl wyTTSService;

    @Autowired
    private ItransLogService transLogService;

    @Override
    public void responseSend(String seq, String message) {
        JSONObject response = JSON.parseObject(message);
        Integer code = response.getInteger("code");
        String msg = response.getString("msg");
        String data = response.getString("data");
        RequestCacheModelV5 cacheModel = requestCacheComponentV5.getCacheIfPresent(seq);
        if (null == cacheModel) return;
        TTControlDTO dto = JSON.parseObject(cacheModel.getModel(), TTControlDTO.class);
        String oldDate = dto.getData();
        /**
         * 如果是用该项目本身自带的网优asr后进行的tt翻译，则变更一下返回参数
         */
        RequestCacheModelV5 wyRequest = wangYouCache.getRequestCacheModel(seq);
        BinaryRequest request = null;
        if (null != wyRequest) {
            Session session = wyRequest.getSession();
            request = wangYouCache.getRequest(seq);
            dto.setAction(request.getAction().name().toUpperCase());
            dto.setStep(ActionEnum.tt.name().toUpperCase());
            //如果是at清理缓存，结束
            if (ActionEnum.at.equals(request.getAction())) wangYouCache.invalidate(seq);
        }

        //获取请求参数
        if (data != null) dto.setData(data);
        dto.setMsg(msg);
        dto.setCode(code);
        cacheModel.getSession().sendText(dto.toJSONString());
        requestCacheComponentV5.invalidate(seq);

        if (null != wyRequest && (ActionEnum.ats.equals(request.getAction()) || ActionEnum.ts.equals(request.getAction()))) {
            Session session = wyRequest.getSession();
            // 如果是发起的ats，或者TS，则还需要调用网优的tts
            wangYouCache.refresh(seq);
            TTSControlDTO ttsDto = new TTSControlDTO();
            ttsDto.setData(dto.getData());
            ttsDto.setAudioFormat(AudioFormatEnum.MP3.getValue());
            ttsDto.setSeq(request.getSeq());
            ttsDto.setTo(dto.getTo());
            ttsDto.setAction(request.getAction().name());
            wyTTSService.tts(session, JSON.toJSONString(ttsDto), session.getAttribute("wyToken"));
        }

        saveTtLog(
                cacheModel.getSession().getAttribute("deviceTag"),
                oldDate,
                data,
                dto.getFrom().longValue(),
                dto.getTo().longValue(),
                dto.getSeq(),
                System.currentTimeMillis() - cacheModel.getStartTime(),
                cacheModel.getSession().getAttribute("ip")
        );

    }

    private void saveTtLog(String deviceTag, String content, String result, Long fromId, Long toId, String seq, Long time, String ip) {
        TransLogDTO transLogDTO = new TransLogDTO();
        transLogDTO.setId(SnowFlake.nextStrId());
        transLogDTO.setResult(result);
        transLogDTO.setContent(content);
        transLogDTO.setToId(toId);
        transLogDTO.setChannelId(DefaultChannelEnum.YUNJI.getId());
        transLogDTO.setResult(result);
        transLogDTO.setFromId(fromId);
        transLogDTO.setSeq(seq);
        transLogDTO.setDeviceId(deviceTag);
        transLogDTO.setTime(time);
        transLogDTO.setIp(ip);
        transLogService.translateLog(transLogDTO);
    }
}
