package cn.acheng1314.trans.websoket.v5.service.responseSend;


import acheng1314.cn.util.SnowFlake;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.pay.utils.StringUtils;
import cn.acheng1314.trans.dto.TransLogDTO;
import cn.acheng1314.trans.dto.ws.v5.ATControlDTO;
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
public class AtResponseServiceImpl implements ResponseSendService {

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
        String step = response.getString("step");
        RequestCacheModelV5 cacheModel = requestCacheComponentV5.getCacheIfPresent(seq);

        if (null == cacheModel) return;
        ATControlDTO dto = JSON.parseObject(cacheModel.getModel(), ATControlDTO.class);
        Session session = cacheModel.getSession();
        dto.setMsg(msg);
        dto.setCode(code);
        dto.setStep(step);
        //获取请求参数
        if (HttpStatus.OK.value() == dto.getCode()) {
            String oldDate = dto.getData();
            dto.setData(data);
            switch (TranslationModeEnum.getTranslationMode(step)){
                case ASR:
                    //需要中间结果
                    if (Boolean.TRUE.equals(dto.getDc())) {
                        dto.setIsLast(false);
                        session.sendText(dto.toJSONString());
                    }
                    //不需要中间结果
                    if (1 == response.getInteger("isLast")) {
                        dto.setIsLast(true);
                        session.sendText(dto.toJSONString());
                        saveAsrLog(
                                cacheModel.getSession().getAttribute("deviceTag"),
                                data,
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
                    break;
            }
        }
        //无结果返回错误消息
        session.sendText(dto.toJSONString());
        if (step.equalsIgnoreCase(TranslationModeEnum.TT.name())) requestCacheComponentV5.invalidate(seq);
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

}
