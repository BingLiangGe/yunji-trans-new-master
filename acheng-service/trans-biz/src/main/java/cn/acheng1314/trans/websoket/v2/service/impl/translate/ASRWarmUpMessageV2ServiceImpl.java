package cn.acheng1314.trans.websoket.v2.service.impl.translate;

import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.dto.WsMessageBindDTO;
import cn.acheng1314.trans.dto.ws.ASRWarmUpModel;
import cn.acheng1314.trans.dto.ws.BaseModel;
import cn.acheng1314.trans.websoket.v2.component.ASRComponentV2;
import cn.acheng1314.trans.websoket.v2.service.IMessageV2Service;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Title: ASR翻译通道预热
 * @Author: X-TAN
 * @Date: 2020/6/18 10:34
 */
@Slf4j
@Service
public class ASRWarmUpMessageV2ServiceImpl implements IMessageV2Service {

    @Autowired
    private ASRComponentV2 asrComponentV2;

    @Override
    public void processMessage(Session session, BaseModel baseModel, WsMessageBindDTO bindDTO) {
        ASRWarmUpModel asrWarmUpModel = asrComponentV2.asrWarmUp(baseModel, bindDTO);
        baseModel.setData(asrWarmUpModel);
        session.sendText(JSON.toJSONString(baseModel));

    }
}
