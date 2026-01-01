package cn.acheng1314.trans.websoket.handler;

import acheng1314.cn.exceptions.BusinessException;
import cn.acheng1314.im.dto.ImMessageInfoDTO;
import cn.acheng1314.im.feign.RemoteMessageHandlerApi;
import cn.acheng1314.netty.config.RsaConfig;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.netty.utils.RSAUtils;
import cn.acheng1314.trans.dto.ControlDTO;
import cn.acheng1314.trans.dto.P2pAckDTO;
import cn.acheng1314.trans.dto.WsMessageBindDTO;
import cn.acheng1314.trans.dto.ws.BaseModel;
import cn.acheng1314.trans.enums.ActionEnum;
import cn.acheng1314.trans.enums.VersionTagEnum;
import cn.acheng1314.trans.ats.service.WangYouAsrRouteService;
import cn.acheng1314.trans.service.IMessageProcessV1Service;
import cn.acheng1314.trans.service.IMessageProcessV2Service;
import cn.acheng1314.trans.service.IMessageProcessV5Service;
import cn.acheng1314.trans.websoket.direct.component.DirectRoutComponent;
import cn.acheng1314.trans.websoket.v1.impl.p2p.P2pAckMessageImpl;
import cn.acheng1314.trans.websoket.v1.impl.translate.TransTtMessageV1ServiceImpl;
import cn.acheng1314.trans.websoket.v5.binary.BinaryBusinessRouteService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class MessageHandlerBuilder {

    @Autowired
    private IMessageProcessV1Service messageProcessV1Service;

    @Autowired
    private IMessageProcessV2Service messageProcessV2Service;

    @Autowired
    private IMessageProcessV5Service messageProcessV5Service;

    @Autowired
    private RemoteMessageHandlerApi remoteMessageHandlerApi;

    @Autowired
    private BinaryBusinessRouteService binaryBusinessRouteService;

    @Autowired
    private TransTtMessageV1ServiceImpl transTtMessageV1Service;

    @Autowired
    private RsaConfig rsaConfig;

    @Autowired
    private WangYouAsrRouteService wangYouAsrRouteService;

    @Autowired
    private P2pAckMessageImpl p2pAckMessageService;

    @Autowired
    private DirectRoutComponent directRoutComponent;


    /**
     * 异步执行
     */
    public void invoke(Session session, String message) {
        message = decode(session, message);
        log.info("请求数据：{}", message);
        BaseModel baseDTO = JSONObject.parseObject(message, BaseModel.class);
        String version = session.getAttribute("version");
        log.info("请求API版本：{}", version);
//        //网优直连
//        if ("direct".equalsIgnoreCase(session.getAttribute("mode")) && ActionEnum.ats.getAction().equalsIgnoreCase(baseDTO.getAction())) {
//            directRoutComponent.route(session, message);
//            return;
//        }

        //IM消息
        if (ActionEnum.im.getAction().equalsIgnoreCase(baseDTO.getAction())) {
            remoteMessageHandlerApi.handler(JSON.parseObject(message, ImMessageInfoDTO.class));
            return;
        }

        if (StringUtils.isNotBlank(version) && version.equals(VersionTagEnum.version_v5.getTag())) {
            transV5(baseDTO, session, message);
            return;
        }

        if (StringUtils.isNotBlank(version) && version.equals(VersionTagEnum.version.getTag())) {
            transV3(baseDTO, session);
            return;
        }
        transV1(baseDTO, session, message);
    }

    /**
     * V1
     *
     * @param baseDTO
     */
    private void transV1(BaseModel baseDTO, Session session, String message) {
        //补一个trans_tt等前端修复了，需要去除
        if ("trans_tt".equalsIgnoreCase(baseDTO.getAction())) {
            transTtMessageV1Service.processMessage(session, JSON.parseObject(message, BaseModel.class), convertWsBindDTO(session));
            return;
        }
        //边检设备ack消息确认
        if (ActionEnum.ack.equals(ActionEnum.getAction(baseDTO.getAction()))){
            P2pAckDTO dto = JSONObject.parseObject(message, P2pAckDTO.class);
            p2pAckMessageService.processMessage(session, dto);
            return;
        }
        ControlDTO controlDTO = JSONObject.parseObject(message, ControlDTO.class);
        controlDTO.setCode(HttpStatus.OK.value());
        controlDTO.setIsEncrypt(Boolean.parseBoolean(session.getAttribute("isEncrypt")));
        controlDTO.setAsrAudioFormat(StringUtils.isBlank(controlDTO.getAsrAudioFormat()) ? session.getAttribute("asrAudioFormat") : controlDTO.getAsrAudioFormat());
        messageProcessV1Service.processMessage(session, controlDTO, convertWsBindDTO(session));
    }

    /**
     * V3
     *
     * @param baseDTO
     */
    private void transV3(BaseModel baseDTO, Session session) {
        baseDTO.setCode(HttpStatus.OK.value());
        messageProcessV2Service.processMessage(session, baseDTO, convertWsBindDTO(session));
    }

    /**
     * V5
     *
     * @param baseDTO
     */
    private void transV5(BaseModel baseDTO, Session session, String message) {
        ActionEnum action = ActionEnum.getAction(baseDTO.getAction());
        /**
         * 如果是binary上送方式，则走新版的上送流程
         */
        if (Boolean.TRUE.equals(Boolean.parseBoolean(session.getAttribute("binary")))
                && (ActionEnum.ats.equals(action) || ActionEnum.at.equals(action) || ActionEnum.asr.equals(action) || ActionEnum.rasr.equals(action))) {
            binaryBusinessRouteService.startOrEnd(session, message, action, session.getAttribute("imei"));
        } else messageProcessV5Service.processMessage(session, message, convertWsBindDTO(session));
    }

    /**
     * 封装传实体
     *
     * @return
     */
    private WsMessageBindDTO convertWsBindDTO(Session session) {
        WsMessageBindDTO bindDTO = new WsMessageBindDTO();
        bindDTO.setDeviceTag(session.getAttribute("imei"));
        bindDTO.setIp(session.getAttribute("ip"));
        bindDTO.setVersion(session.getAttribute("version"));
        return bindDTO;
    }

    /**
     * 解码
     *
     * @return
     */
    private String decode(Session session, String message) {
        boolean isEncrypt = Boolean.parseBoolean(session.getAttribute("isEncrypt"));
        String sdkVersion = session.getAttribute("version");
        if (isEncrypt) {
            try {
                return RSAUtils.decrypt(message, rsaConfig.getPrivatekey());
            } catch (Exception e) {
                //版本区分
                if (StringUtils.isNotBlank(sdkVersion) && sdkVersion.equals(VersionTagEnum.version.getTag())) {
                    messageProcessV2Service.sendValidFailedMsg(session, new BaseModel());
                } else {
                    messageProcessV1Service.sendValidFailedMsg(session, new ControlDTO());
                }
                log.info("解密报错", e);
                throw new BusinessException("解密错误");
            }
        }
        return message;
    }

}
