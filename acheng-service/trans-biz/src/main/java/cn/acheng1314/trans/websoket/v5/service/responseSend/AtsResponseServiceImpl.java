package cn.acheng1314.trans.websoket.v5.service.responseSend;

import acheng1314.cn.util.SnowFlake;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.dto.TransLogDTO;
import cn.acheng1314.trans.dto.ws.v5.ATSControlDTO;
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
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class AtsResponseServiceImpl implements ResponseSendService {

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
        ATSControlDTO dto = JSON.parseObject(cacheModel.getModel(), ATSControlDTO.class);
        Session session = cacheModel.getSession();
        dto.setMsg(msg);
        dto.setCode(code);
        dto.setStep(step);
        //获取请求参数
        if (HttpStatus.OK.value() == dto.getCode()) {
            String oldDate = dto.getData();
            dto.setData(data);
            dto.setFlag(flag);
            //成功后更新dto，保证data为最新结果
            switch (TranslationModeEnum.getTranslationMode(step)) {
                case ASR:
                    //需要中间结果
                    if (Boolean.TRUE.equals(dto.getDc())) {
                        dto.setIsLast(1 == response.getInteger("isLast"));
                        session.sendText(dto.toJSONString());
                    }
                    //不需要中间结果
                    else if (1 == response.getInteger("isLast")) {
                        dto.setIsLast(true);
                        session.sendText(dto.toJSONString());
                    }
                    //结束时保存记录
                    if (1 == response.getInteger("isLast")) {
                        saveAsrLog(
                                cacheModel.getSession().getAttribute("deviceTag"),
                                dto.getData(),
                                dto.getFrom().longValue(),
                                dto.getSeq(),
                                System.currentTimeMillis() - cacheModel.getStartTime(),
                                session.getAttribute("ip")
                        );
                        cacheModel = RequestCacheModelV5.builder(session, dto, cacheModel.getStartTime());
                        requestCacheComponentV5.updateModel(seq, cacheModel);
                    }
                    return;
                case TT:
                    saveTtLog(
                            cacheModel.getSession().getAttribute("deviceTag"),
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
                            cacheModel.getSession().getAttribute("deviceTag"),
                            oldDate,
                            data,
                            dto.getFrom().longValue(),
                            dto.getTo().longValue(),
                            dto.getSeq(),
                            System.currentTimeMillis() - cacheModel.getStartTime(),
                            session.getAttribute("ip")
                    );
                    break;
            }
        }
        //没有data数据，也要发送消息给客户端
        dto.setIsLast(true);
        session.sendText(dto.toJSONString());
        //如果是tts，清理缓存
        if (step.equalsIgnoreCase(TranslationModeEnum.TTS.name())) {
            if (dto.getReturnDataType().equalsIgnoreCase("url")) requestCacheComponentV5.invalidate(seq);
            if (dto.getReturnDataType().equalsIgnoreCase("stream") && flag.equals("end"))
                requestCacheComponentV5.invalidate(seq);
        }
    }

    private void saveAsrLog(String deviceTag, String result, Long fromId, String seq, Long time, String ip) {
        TransLogDTO transLogDTO = new TransLogDTO();
        transLogDTO.setId(SnowFlake.nextStrId());
        transLogDTO.setResult(result);
        transLogDTO.setChannelId(DefaultChannelEnum.YUNJI.getId());
        transLogDTO.setFromId(fromId);
        transLogDTO.setToId(fromId);
        transLogDTO.setSeq(seq);
        transLogDTO.setDeviceId(deviceTag);
        transLogDTO.setTime(time);
        transLogDTO.setIp(ip);
        transLogService.asrLog(transLogDTO);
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
        transLogDTO.setFromId(toId);
        transLogDTO.setToId(toId);
        transLogDTO.setChannelId(DefaultChannelEnum.YUNJI.getId());
        transLogDTO.setFromId(fromId);
        transLogDTO.setSeq(seq);
        transLogDTO.setDeviceId(deviceTag);
        transLogDTO.setTime(time);
        transLogDTO.setIp(ip);
        transLogService.ttsLog(transLogDTO);
    }
}
