package cn.acheng1314.trans.websoket.direct.callback;

import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.dto.WsMessageBindDTO;
import cn.acheng1314.trans.dto.ws.v5.ASRControlDTO;
import cn.acheng1314.trans.dto.ws.v5.TTControlDTO;
import cn.acheng1314.trans.enums.ActionEnum;
import cn.acheng1314.trans.websoket.v5.binary.model.BinaryRequest;
import cn.acheng1314.trans.websoket.v5.component.RequestCacheModelV5;
import cn.acheng1314.trans.websoket.v5.service.impl.TTMessageV5ServiceImpl;
import cn.acheng1314.trans.websoket.direct.cache.WangYouCache;
import cn.acheng1314.trans.websoket.direct.property.WangYouProperty;
import cn.acheng1314.wangyou.utils.WYMobileUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class WyAsrCallBack {

    @Autowired
    private WangYouCache wangYouCache;

    @Autowired
    private WangYouProperty wangYouProperty;

    @Autowired
    private TTMessageV5ServiceImpl ttMessageV5Service;

    /**
     * ASR回调
     *
     * @param success 是否成功
     * @param seq     请求唯一标识
     * @param msg     消息
     * @param data    返回内容
     * @param release 如果出现了错误，请求帮忙释放的资源方法
     */
    public void callback(boolean success, String seq, String msg, String data, Runnable release) {
        try {
            RequestCacheModelV5 cacheModel = wangYouCache.getRequestCacheModel(seq);
            ASRControlDTO dto = JSONObject.parseObject(cacheModel.getModel(), ASRControlDTO.class);
            Session session = cacheModel.getSession();
            BinaryRequest request = wangYouCache.getRequest(seq);
            dto.setFlag(null);
            if (data != null) {
                dto.setEncrypt(true);
                dto.setData(data);
                dto.setCode(HttpStatus.OK.value());
            } else {
                dto.setCode(1001);
                dto.setMsg("识别失败");
            }

            if (!ActionEnum.asr.equals(request.getAction())) {
                dto.setStep(ActionEnum.asr.name().toUpperCase());
            }
            String json;
            try {
                json = WYMobileUtil.decodeData(session.getAttribute("imei"), wangYouProperty.getAppId(), dto.getData(), session.getAttribute("wyToken"));
            } catch (Exception e) {
                release.run();
                log.error("反解密失败！imei:{}不正确！seq:{}", session.getAttribute("imei"), dto.getSeq());
                return;
            }
            JSONObject jsonObject = JSON.parseObject(json);
            String decodeResult = jsonObject.getString("result");
            Integer isLast = jsonObject.getInteger("isLast");
            log.info("网优 -> ASR回传数据 -> seq:{}, dc:{}, isLast:{}, result:{}", dto.getSeq(), dto.getDc(), 1 == isLast, decodeResult);
            if (Boolean.FALSE.equals(dto.getDc()) && 1 == isLast) {
                cacheModel.getSession().sendText(dto.toJSONString());
                if (ActionEnum.asr.equals(request.getAction())) wangYouCache.invalidate(seq);
                else invoke(session, dto, decodeResult);
                return;
            }

            if (Boolean.TRUE.equals(dto.getDc())) {
                cacheModel.getSession().sendText(dto.toJSONString());
                if (1 == jsonObject.getInteger("isLast")) {
                    if (ActionEnum.asr.equals(request.getAction())) wangYouCache.invalidate(seq);
                    else invoke(session, dto, decodeResult);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void invoke(Session session, ASRControlDTO dto, String decodeData) {
        wangYouCache.refresh(dto.getSeq());
        TTControlDTO ttControlDTO = new TTControlDTO();
        ttControlDTO.setFrom(dto.getFrom());
        ttControlDTO.setTo(dto.getTo());
        ttControlDTO.setAction(dto.getAction());
        ttControlDTO.setData(decodeData);
        ttControlDTO.setSeq(dto.getSeq());
        WsMessageBindDTO bindDTO = new WsMessageBindDTO();
        bindDTO.setDeviceTag(session.getAttribute("imei"));
        ttMessageV5Service.processMessage(session, JSON.toJSONString(ttControlDTO), bindDTO);
    }
}
