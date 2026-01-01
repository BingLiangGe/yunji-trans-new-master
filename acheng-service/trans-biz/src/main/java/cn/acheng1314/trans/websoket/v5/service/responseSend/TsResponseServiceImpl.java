package cn.acheng1314.trans.websoket.v5.service.responseSend;

import acheng1314.cn.util.SnowFlake;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.dto.TransLogDTO;
import cn.acheng1314.trans.dto.ws.v5.TSControlDTO;
import cn.acheng1314.trans.enums.DefaultChannelEnum;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.service.ItransLogService;
import cn.acheng1314.trans.websoket.v5.component.RequestCacheComponentV5;
import cn.acheng1314.trans.websoket.v5.component.RequestCacheModelV5;
import cn.acheng1314.trans.websoket.v5.service.ResponseSendService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class TsResponseServiceImpl implements ResponseSendService {

    @Autowired
    private RequestCacheComponentV5 requestCacheComponentV5;

    @Autowired
    private ItransLogService transLogService;

    @Override
    public void responseSend(String seq, String message) {
        JSONObject response = JSON.parseObject(message);
        Integer code = response.getInteger("code");
        String msg = response.getString("msg");
        String data = response.getString("data");
        String flag = response.getString("flag");
        String step = response.getString("step");
        RequestCacheModelV5 cacheModel = requestCacheComponentV5.getCacheIfPresent(seq);
        if (null == cacheModel) return;
        TSControlDTO dto = JSON.parseObject(cacheModel.getModel(), TSControlDTO.class);
        String oldDate = dto.getData();
        Session session = cacheModel.getSession();
        //获取请求参数
        if (data != null) {
            dto.setStep(step);
            dto.setData(data);
        }
        dto.setData(data);
        dto.setMsg(msg);
        dto.setCode(code);
        session.sendText(dto.toJSONString());

        switch (TranslationModeEnum.getTranslationMode(step)) {
            case TT:
                saveTtLog(
                        session.getAttribute("imei"),
                        oldDate,
                        data,
                        dto.getFrom().longValue(),
                        dto.getTo().longValue(),
                        dto.getSeq(),
                        System.currentTimeMillis() - cacheModel.getStartTime(),
                        session.getAttribute("ip")
                );
                cacheModel = RequestCacheModelV5.builder(session, dto, cacheModel.getStartTime());
                requestCacheComponentV5.updateModel(seq, cacheModel);
                break;
            case TTS:
                saveTtsLog(
                        session.getAttribute("imei"),
                        oldDate,
                        data,
                        dto.getFrom().longValue(),
                        dto.getTo().longValue(),
                        dto.getSeq(),
                        System.currentTimeMillis() - cacheModel.getStartTime(),
                        session.getAttribute("ip")
                );
                dto.setFlag(flag);
                if (dto.getReturnDataType().equalsIgnoreCase("url")) requestCacheComponentV5.invalidate(seq);
                else {
                    if (dto.getReturnDataType().equalsIgnoreCase("stream") && flag.equals("end"))
                        requestCacheComponentV5.invalidate(seq);
                }
        }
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

    private void saveTtsLog(String deviceTag, String content, String result, Long fromId, Long toId, String seq, Long time, String ip) {
        TransLogDTO transLogDTO = new TransLogDTO();
        transLogDTO.setId(SnowFlake.nextStrId());
        transLogDTO.setResult(result);
        transLogDTO.setContent(content);
        transLogDTO.setToId(toId);
        transLogDTO.setFromId(toId);
        transLogDTO.setChannelId(DefaultChannelEnum.YUNJI.getId());
        transLogDTO.setFromId(fromId);
        transLogDTO.setSeq(seq);
        transLogDTO.setDeviceId(deviceTag);
        transLogDTO.setTime(time);
        transLogDTO.setIp(ip);
        transLogService.ttsLog(transLogDTO);
    }
}
