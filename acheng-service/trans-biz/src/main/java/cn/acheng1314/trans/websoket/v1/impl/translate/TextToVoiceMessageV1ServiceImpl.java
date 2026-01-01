package cn.acheng1314.trans.websoket.v1.impl.translate;

import cn.acheng1314.device.feign.RemoteDeviceApi;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.components.YunjiPoolComponent;
import cn.acheng1314.trans.dto.ControlDTO;
import cn.acheng1314.trans.dto.WsMessageBindDTO;
import cn.acheng1314.trans.websoket.v1.IMessageV1Service;
import cn.acheng1314.yunji.bean.TtsDTO;
import com.alibaba.fastjson.JSON;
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
public class TextToVoiceMessageV1ServiceImpl implements IMessageV1Service {

    @Autowired
    private YunjiPoolComponent component;

    @Autowired
    private RemoteDeviceApi remoteDeviceApi;

    @Override
    public void processMessage(Session session, ControlDTO dto, WsMessageBindDTO bindDTO) {
        log.info("[TTS] -> 请求参数 -> {}", JSON.toJSONString(dto));
        if (StringUtils.isBlank(dto.getSeq())) {
            dto.setCode(HttpStatus.BAD_REQUEST.value());
            dto.setMsg("seq不能为空！");
            session.sendText(JSON.toJSONString(dto));
            return;
        }
        if (StringUtils.isBlank(dto.getTtsAudioFormat())) {
            dto.setCode(HttpStatus.BAD_REQUEST.value());
            dto.setMsg("ttsAudioFormat不能为空！");
            session.sendText(JSON.toJSONString(dto));
            return;
        }
        if (null == dto.getData().getToId() || 0 == dto.getData().getToId()) {
            dto.setCode(HttpStatus.BAD_REQUEST.value());
            dto.setMsg("toId不能为空！");
            session.sendText(JSON.toJSONString(dto));
            return;
        }
        if (StringUtils.isBlank(dto.getData().getData())) {
            dto.setCode(HttpStatus.BAD_REQUEST.value());
            dto.setMsg("data不能为空");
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
        component.tts(
                new TtsDTO(
                        dto.getData().getData(),
                        dto.getSeq(),
                        dto.getTtsAudioFormat(),
                        dto.getData().getToId().intValue(),
                        dto.getReturnDataType(),
                        dto.getAction()
                ),
                bindDTO.getDeviceTag(), dto.getReceiver());
    }
}
