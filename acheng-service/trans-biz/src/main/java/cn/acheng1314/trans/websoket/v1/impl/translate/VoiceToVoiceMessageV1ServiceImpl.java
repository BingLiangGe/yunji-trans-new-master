package cn.acheng1314.trans.websoket.v1.impl.translate;

import cn.acheng1314.device.feign.RemoteDeviceApi;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.components.YunjiPoolComponent;
import cn.acheng1314.trans.dto.ControlDTO;
import cn.acheng1314.trans.dto.WsMessageBindDTO;
import cn.acheng1314.trans.websoket.v1.IMessageV1Service;
import cn.acheng1314.yunji.bean.AtsDoing;
import cn.acheng1314.yunji.bean.AtsEnd;
import cn.acheng1314.yunji.bean.AtsStart;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/**
 * @Title: ATS服务路由
 * @Author: X-TAN
 * @Date: 2020/5/14 11:33
 */
@Slf4j
@Service
public class VoiceToVoiceMessageV1ServiceImpl implements IMessageV1Service {


    @Autowired
    private YunjiPoolComponent component;

    @Autowired
    private RemoteDeviceApi remoteDeviceApi;

    @Override
    public void processMessage(Session session, ControlDTO dto, WsMessageBindDTO bindDTO) {
        if (StringUtils.isBlank(dto.getSeq())) {
            dto.setCode(HttpStatus.BAD_REQUEST.value());
            dto.setMsg("seq不能为空！");
            session.sendText(JSON.toJSONString(dto));
            return;
        }
        if (StringUtils.isBlank(dto.getFlag())) {
            dto.setCode(HttpStatus.BAD_REQUEST.value());
            dto.setMsg("flag不能为空！");
            session.sendText(JSON.toJSONString(dto));
            return;
        }
        switch (dto.getFlag()) {
            case startFlag: {
                if (StringUtils.isBlank(dto.getTtsAudioFormat())) {
                    dto.setCode(HttpStatus.BAD_REQUEST.value());
                    dto.setMsg("ttsAudioFormat不能为空！");
                    session.sendText(JSON.toJSONString(dto));
                    return;
                }
                if (StringUtils.isBlank(dto.getAsrAudioFormat())) {
                    dto.setCode(HttpStatus.BAD_REQUEST.value());
                    dto.setMsg("asrAudioFormat不能为空！");
                    session.sendText(JSON.toJSONString(dto));
                    return;
                }
                if (null == dto.getData().getFromId() || 0 == dto.getData().getFromId()) {
                    dto.setCode(HttpStatus.BAD_REQUEST.value());
                    dto.setMsg("fromId不能为空！");
                    session.sendText(JSON.toJSONString(dto));
                    return;
                }
                if (null == dto.getData().getToId() || 0 == dto.getData().getToId()) {
                    dto.setCode(HttpStatus.BAD_REQUEST.value());
                    dto.setMsg("toId不能为空！");
                    session.sendText(JSON.toJSONString(dto));
                    return;
                }
                log.info("[ATS] -> START -> 请求参数 -> {}", JSON.toJSONString(dto));
//                DeviceMatchDTO matchDTO = new DeviceMatchDTO();
//                matchDTO.setDeviceId(bindDTO.getDeviceTag());
//                ResponseWrap<ImResponse.Info> matchDevice = remoteDeviceApi.getMatchDevice(matchDTO);
//                log.info("[ats] -> start -> 查询到的IM信息为：{}", JSON.toJSONString(matchDevice));
//                if (HttpStatus.OK.value() != matchDevice.getCode() ||
//                        null == matchDevice.getData() ||
//                        null == matchDevice.getData().getMatchDeviceId() ||
//                        !matchDevice.getData().getMatchDeviceId().equalsIgnoreCase(dto.getReceiver())) {
//                    dto.setReceiver(null);
//                }
                component.atsStart(new AtsStart(
                        dto.getData().getFromId().intValue(),
                        dto.getData().getToId().intValue(),
                        startFlag,
                        dto.getAsrAudioFormat(),
                        dto.getTtsAudioFormat(),
                        dto.getSeq(),
                        dto.getReturnDataType()
                ), bindDTO.getDeviceTag(), dto.getReceiver());
                break;
            }
            case doingFlag: {
                if (StringUtils.isBlank(dto.getData().getData())) {
                    dto.setCode(HttpStatus.BAD_REQUEST.value());
                    dto.setMsg("data不能为空！");
                    session.sendText(JSON.toJSONString(dto));
                    return;
                }
                component.atsDoing(new AtsDoing(doingFlag, dto.getSeq(), dto.getData().getData()));
                break;
            }
            case endFlag: {
                log.info("[ATS] -> END -> 请求参数 -> {}", JSON.toJSONString(dto));
                component.atsEnd(new AtsEnd(endFlag, dto.getSeq()));
                break;
            }
            default: {
                dto.setCode(HttpStatus.BAD_REQUEST.value());
                session.sendText(JSON.toJSONString(dto));
            }
        }
    }
}
