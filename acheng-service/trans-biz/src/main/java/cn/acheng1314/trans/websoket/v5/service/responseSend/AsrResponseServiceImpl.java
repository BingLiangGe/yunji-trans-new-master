package cn.acheng1314.trans.websoket.v5.service.responseSend;

import acheng1314.cn.util.SnowFlake;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.pay.utils.StringUtils;
import cn.acheng1314.trans.dto.TransLogDTO;
import cn.acheng1314.trans.dto.ws.v5.ASRControlDTO;
import cn.acheng1314.trans.enums.DefaultChannelEnum;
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
public class AsrResponseServiceImpl implements ResponseSendService {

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
        RequestCacheModelV5 cacheModel = requestCacheComponentV5.getCacheIfPresent(seq);
        ASRControlDTO dto = JSONObject.parseObject(cacheModel.getModel(), ASRControlDTO.class);
        Session session = cacheModel.getSession();
        dto.setMsg(msg);
        dto.setCode(code);
        if (HttpStatus.OK.value() == dto.getCode()) {
            dto.setData(data);
            //需要中间结果
            if (Boolean.TRUE.equals(dto.getDc())) {
                dto.setIsLast(false);
                session.sendText(dto.toJSONString());
            }
            //不需要中间结果
            if (1 == response.getInteger("isLast")) {
                dto.setIsLast(true);
                session.sendText(dto.toJSONString());
                requestCacheComponentV5.invalidate(seq);
                saveLog(
                        session.getAttribute("imei"),
                        data,
                        dto.getFrom().longValue(),
                        dto.getSeq(),
                        System.currentTimeMillis() - cacheModel.getStartTime(),
                        session.getAttribute("ip")
                );
            }
            return;
        }
        //无结果，返回错误消息
        session.sendText(dto.toJSONString());
        //如果返回的code不为403，"未发起start请求的错误"，才回收缓存
        if (HttpStatus.FORBIDDEN.value()!= dto.getCode()) requestCacheComponentV5.invalidate(seq);
    }

    private void saveLog(String deviceTag, String result, Long fromId, String seq, Long time, String ip) {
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


}
