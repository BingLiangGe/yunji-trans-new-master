package cn.acheng1314.trans.websoket.v1.impl.realtime;

import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.cache.RealTimeTransferCache;
import cn.acheng1314.trans.dto.ControlDTO;
import cn.acheng1314.trans.dto.StringMsgDTO;
import cn.acheng1314.trans.dto.WsMessageBindDTO;
import cn.acheng1314.trans.dto.ws.BaseModel;
import cn.acheng1314.trans.dto.ws.STNModel;
import cn.acheng1314.trans.websoket.v1.IMessageV1Service;
import cn.acheng1314.trans.websoket.v2.service.impl.realtime.IflytekRealTimeTransferMessageV2ServiceImpl;
import cn.acheng1314.trans.websoket.v2.service.impl.realtime.YouDaoRealTimeTransferMessageV2ServiceImpl;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/7/5 17:46
 */
@Slf4j
@Service
public class RealTimeTransferMessageV1ServiceImpl implements IMessageV1Service {

    @Autowired
    private RealTimeTransferCache realTimeTransferCache;

    @Autowired
    private YouDaoRealTimeTransferMessageV2ServiceImpl youDaoRealTimeTransferMessageService;

    @Autowired
    private IflytekRealTimeTransferMessageV2ServiceImpl iflytekRealTimeTransferMessageService;

    @Override
    public void processMessage(Session session, ControlDTO message, WsMessageBindDTO bindDTO) {
        //由于观察者模式原因，老版本和新版本不能同时使用
        BaseModel baseModel = coverBaseMode(message);
        switch (realTimeTransferCache.translatorName()) {
            case YOUDAO: {
                youDaoRealTimeTransferMessageService.processMessage(session, baseModel, bindDTO);
                break;
            }
            case IFLYTEK: {
                iflytekRealTimeTransferMessageService.processMessage(session, baseModel, bindDTO);
                break;
            }
            default:
                throw new IllegalStateException("实时转写无法找到转写提供者，请检查是否指定了正确的转写提供者 当前指定的转写提供者为: " + realTimeTransferCache.translatorName());
        }
    }

    private BaseModel coverBaseMode(ControlDTO dto) {
        StringMsgDTO data = dto.getData();

        //创建base
        BaseModel baseModel = new BaseModel();
        baseModel.setAction(dto.getAction());
        baseModel.setSeq(dto.getSeq());
        baseModel.setCode(dto.getCode());

        //创建stnModel
        STNModel stnModel = new STNModel();
        stnModel.setFlag(dto.getFlag());
        stnModel.setData(data.getData());
        stnModel.setFromId(data.getFromId().intValue());
        stnModel.setToId(data.getToId().intValue());
        stnModel.setAudioFormat(dto.getAsrAudioFormat());

        baseModel.setData(JSONObject.parseObject(JSONObject.toJSONString(stnModel)));
        return baseModel;
    }
}
