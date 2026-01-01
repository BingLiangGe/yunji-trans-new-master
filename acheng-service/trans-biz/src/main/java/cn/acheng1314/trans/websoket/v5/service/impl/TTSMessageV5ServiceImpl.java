package cn.acheng1314.trans.websoket.v5.service.impl;

import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.components.YunjiPoolComponent;
import cn.acheng1314.trans.dto.WsMessageBindDTO;
import cn.acheng1314.trans.dto.ws.v5.TTSControlDTO;
import cn.acheng1314.trans.enums.ActionEnum;
import cn.acheng1314.trans.enums.ResponseStatusEnum;
import cn.acheng1314.trans.websoket.v5.component.RequestCacheComponentV5;
import cn.acheng1314.trans.websoket.v5.component.RequestCacheModelV5;
import cn.acheng1314.trans.websoket.v5.service.IMessageV5Service;
import cn.acheng1314.yunji.bean.TtsDTO;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/**
 * @Title: TTS服务
 * @Author: X-TAN
 * @Date: 2020/5/14 11:33
 */
@Slf4j
@Service
public class TTSMessageV5ServiceImpl implements IMessageV5Service {

    @Autowired
    private YunjiPoolComponent component;

    @Autowired
    private RequestCacheComponentV5 cacheComponent;

    @Override
    public void processMessage(Session session, String message, WsMessageBindDTO bindDTO) {
        TTSControlDTO dto = JSONObject.parseObject(message, TTSControlDTO.class);
        if (StringUtils.isBlank(dto.getSeq())) {
            dto.fail(ResponseStatusEnum.SEQ_NOT_BLANK);
            session.sendText(JSON.toJSONString(dto));
            return;
        }
        if (StringUtils.isBlank(dto.getAudioFormat())) {
            dto.fail(ResponseStatusEnum.AUDIO_FORMAT_FAIL);
            session.sendText(JSON.toJSONString(dto));
            return;
        }
        if (null == dto.getTo() || 0 == dto.getTo()) {
            dto.fail(ResponseStatusEnum.TARGET_LANG_NOT_FOUND);
            session.sendText(JSON.toJSONString(dto));
            return;
        }
        if (StringUtils.isBlank(dto.getData())) {
//            dto.setCode(HttpStatus.BAD_REQUEST.value());
//            dto.setMsg("data不能为空");
//            dto.setData(null);
            session.sendText(JSON.toJSONString(dto));
            return;
        }
//        DeviceMatchDTO matchDTO = new DeviceMatchDTO();
//        matchDTO.setDeviceId(bindDTO.getDeviceTag());
//        ResponseWrap<ImResponse.Info> matchDevice = remoteDeviceApi.getMatchDevice(matchDTO);
//        log.info("[tts] -> 查询到的IM信息为：{}", JSON.toJSONString(matchDevice));
//        if (HttpStatus.OK.value() != matchDevice.getCode() ||
//                null == matchDevice.getData() ||
//                StringUtils.isBlank(matchDevice.getData().getMatchDeviceId()) ||
//                !matchDevice.getData().getMatchDeviceId().equalsIgnoreCase(dto.getReceiver())) {
//            dto.setReceiver(null);
//        }
        cacheComponent.putModel(dto.getSeq(), RequestCacheModelV5.builder(session, dto, System.currentTimeMillis()));
        component.tts(
                new TtsDTO(
                        dto.getData(),
                        dto.getSeq(),
                        dto.getAudioFormat(),
                        dto.getTo(),
                        dto.getReturnDataType(),
                        ActionEnum.tts.name().toUpperCase()
                ),
                bindDTO.getDeviceTag(), dto.getReceiver());
    }
}
