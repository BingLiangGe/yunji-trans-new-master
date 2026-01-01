package cn.acheng1314.trans.websoket.v2.service.impl.translate;

import cn.acheng1314.device.enums.AppSystemCodeEnum;
import cn.acheng1314.device.enums.SysTypeEnum;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.cache.VipConfigCache;
import cn.acheng1314.trans.dto.WsMessageBindDTO;
import cn.acheng1314.trans.translation.common.model.ChannelResponseModel;
import cn.acheng1314.trans.dto.ws.BaseModel;
import cn.acheng1314.trans.dto.ws.TTModel;
import cn.acheng1314.trans.websoket.v2.component.TranslateComponentV2;
import cn.acheng1314.trans.websoket.v2.service.IMessageV2Service;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Title: TT服务
 * @Author: X-TAN
 * @Date: 2020/5/14 11:33
 */
@Slf4j
@Service
public class TextToTextMessageV2ServiceImpl implements IMessageV2Service {

    @Autowired
    private TranslateComponentV2 translateComponentV2;

    @Autowired
    private VipConfigCache vipConfigCache;

    @Override
    public void processMessage(Session session, BaseModel baseModel, WsMessageBindDTO bindDTO) {

        log.info("【「TT」】请求参数 ->【「TT」】访问用户：{},【「TT」请求参数「ControlDTO」：{}, 【「TT」】请求参数「WsMessageBindDTO」:{}", session.id().asLongText(), JSON.toJSONString(baseModel), JSON.toJSONString(bindDTO));

        //获取请求参数
        TTModel ttModel = JSONObject.parseObject(baseModel.getData().toString(), TTModel.class);

        //访问渠道并且保存翻译记录
        ChannelResponseModel tt = translateComponentV2.tt(session, bindDTO, baseModel, ttModel, null);

//        AppSystemCodeEnum appSystemCodeEnum =bindDTO.getServerEnum().getCodeEnum();
//        if (appSystemCodeEnum != null){
//            vipConfigCache.increment(bindDTO.getDeviceTag(), appSystemCodeEnum.name(), -1);
//        }
        log.info("【「TT」】翻译服务 ->【「TT」】访问用户：{},【「TT」】翻译时间：{},【「TT」】返回结果：{}", session.id().asLongText(), tt.getTime(), JSON.toJSONString(tt));
    }

}
