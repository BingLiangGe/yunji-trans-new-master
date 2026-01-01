package cn.acheng1314.trans.websoket.v5.service.responseSend;

import acheng1314.cn.util.SnowFlake;
import cn.acheng1314.trans.dto.TransLogDTO;
import cn.acheng1314.trans.dto.ws.v5.TTSControlDTO;
import cn.acheng1314.trans.enums.DefaultChannelEnum;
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
public class TtsResponseServiceImpl implements ResponseSendService {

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
        RequestCacheModelV5 cacheModel = requestCacheComponentV5.getCacheIfPresent(seq);
        if (null == cacheModel) return;
        TTSControlDTO dto = JSON.parseObject(cacheModel.getModel(), TTSControlDTO.class);
        String oldDate = dto.getData();
        //获取请求参数
        if (data != null) {
            dto.setData(data);
            dto.setFlag(flag);
            dto.setData(data);
        }
        dto.setMsg(msg);
        dto.setCode(code);
        cacheModel.getSession().sendText(dto.toJSONString());

        saveTtsLog(
                cacheModel.getSession().getAttribute("deviceTag"),
                oldDate,
                data,
                dto.getTo().longValue(),
                dto.getSeq(),
                System.currentTimeMillis() - cacheModel.getStartTime(),
                cacheModel.getSession().getAttribute("ip")
        );

        if (dto.getReturnDataType().equalsIgnoreCase("url")) requestCacheComponentV5.invalidate(seq);
        else if (dto.getReturnDataType().equalsIgnoreCase("stream") && flag.equals("end"))
            requestCacheComponentV5.invalidate(seq);
    }

    private void saveTtsLog(String deviceTag, String content, String result, Long toId, String seq, Long time, String ip) {
        TransLogDTO transLogDTO = new TransLogDTO();
        transLogDTO.setId(SnowFlake.nextStrId());
        transLogDTO.setResult(result);
        transLogDTO.setContent(content);
        transLogDTO.setToId(toId);
        transLogDTO.setChannelId(DefaultChannelEnum.YUNJI.getId());
        transLogDTO.setFromId(toId);
        transLogDTO.setSeq(seq);
        transLogDTO.setDeviceId(deviceTag);
        transLogDTO.setTime(time);
        transLogDTO.setIp(ip);
        transLogService.ttsLog(transLogDTO);
    }
}
