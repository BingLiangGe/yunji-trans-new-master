package cn.acheng1314.trans.websoket.v2.service.impl.realtime;

import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.cache.RealTimeTransferCache;
import cn.acheng1314.trans.dto.WsMessageBindDTO;
import cn.acheng1314.trans.dto.ws.BaseModel;
import cn.acheng1314.trans.websoket.v2.service.IMessageV2Service;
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
public class RealTimeTransferMessageV2ServiceImpl implements IMessageV2Service {

    @Autowired
    private RealTimeTransferCache realTimeTransferCache;

    @Autowired
    private YouDaoRealTimeTransferMessageV2ServiceImpl youDaoRealTimeTransferMessageService;

    @Autowired
    private IflytekRealTimeTransferMessageV2ServiceImpl iflytekRealTimeTransferMessageService;

    @Autowired
    private WangYouRealTimeTransferMessageV2ServiceImpl wangYouRealTimeTransferMessageV2Service;

    @Override
    public void processMessage(Session session, BaseModel baseModel, WsMessageBindDTO bindDTO) {
        switch (realTimeTransferCache.translatorName()) {
            case YOUDAO: {
                youDaoRealTimeTransferMessageService.processMessage(session, baseModel, bindDTO);
                break;
            }
            case IFLYTEK: {
                iflytekRealTimeTransferMessageService.processMessage(session, baseModel, bindDTO);
                break;
            }
            case WANGYOU:
                wangYouRealTimeTransferMessageV2Service.processMessage(session, baseModel, bindDTO);
                break;
            default:
                throw new IllegalStateException("实时转写无法找到转写提供者，请检查是否指定了正确的转写提供者 当前指定的转写提供者为: " + realTimeTransferCache.translatorName());
        }
    }
}
