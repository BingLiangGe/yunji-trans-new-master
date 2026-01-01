package cn.acheng1314.trans.websoket.v2.component;

import acheng1314.cn.enums.AudioFormatEnum;
import acheng1314.cn.util.SnowFlake;
import cn.acheng1314.trans.cache.*;
import cn.acheng1314.trans.dto.WsMessageBindDTO;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import cn.acheng1314.trans.translation.TranslatorElection;
import cn.acheng1314.trans.translation.common.model.ChannelResponseModel;
import cn.acheng1314.trans.dto.ws.ASRModel;
import cn.acheng1314.trans.dto.ws.ASRWarmUpModel;
import cn.acheng1314.trans.dto.ws.BaseModel;
import cn.acheng1314.trans.translation.common.model.basics.TranslateRequestModel;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Title: 如果路由的ASR渠道无法翻译，则启用备用渠道进行ASR翻译
 * @Author: X-TAN
 * @Date: 2020/5/14 11:33
 */

@Slf4j
@Component
public class ASRComponentV2 {

    @Autowired
    private ChannelsLanguageCache channelsLanguageCache;

    @Autowired
    private BaseComponentV2 baseComponentV2;

    @Autowired
    private ChannelASRWarmUpDataCache channelASRWarmUpDataCache;

    @Autowired
    private ChannelASRPreheatTimeCache channelASRPreheatTimeCache;

    @Autowired
    private ChannelWeightCache channelWeightCache;

    @Autowired
    private ChannelDeviceRegionCache channelDeviceRegionCache;

    @Autowired
    private TranslatorElection translatorElection;

    /**
     * 启用备用的ASR翻译
     *
     * @param request  第一次请求的，翻译请求参数
     * @param response 第一次请求的，翻译返回参数
     */
    public void asrAlternative(String tag, TranslateRequestModel request, ChannelResponseModel response, ASRModel dto, WsMessageBindDTO bindDTO) {

        //如果第一次翻译是成功的，则不需要走备选通道进行二次翻译
        if (Boolean.TRUE.equals(response.getSuccess())) {
            return;
        }

        log.info("【「ASR」】音频识别失败 -> 识别失败机器seq:{}, 识别失败渠道为：{}, 请求参数「ControlDTO」：{}, 请求参数「WsMessageBindDTO」：{}",
                tag, response.getTranslatorName(), JSON.toJSONString(dto), JSON.toJSONString(bindDTO));

        //如果渠道有绑定翻译通道，则获取渠道绑定的翻译通道列表。否则取默认的权重翻译通道列表
        List<TranslatorNameEnum> channels = channelDeviceRegionCache.getChannels(request.getDeviceTag());
        List<TranslatorNameEnum> channelWeightList = new ArrayList<>(CollectionUtils.isNotEmpty(channels) ? channels : channelWeightCache.getChannelWeightList(request.getTranslationMode()));

        //移除当前翻译不过的渠道
        channelWeightList.remove(response.getTranslatorName());

        //过滤出支持的通道
        //结果为权重从大到小，并且还支持该语种asr的列表
        //目前默认跑ALEFEN
        List<TranslatorNameEnum> filterEndList = channelWeightList.stream()
                .filter(TranslatorNameEnum.ALEFEN::equals)
                .filter(item -> channelsLanguageCache.existLanguage(request.getSourcesLanguageId(), item, request.getTranslationMode()))
                .collect(Collectors.toList());

        //log.info("【「ASR」】音频重新识别支持渠道 -> 识别失败机器seq:{}, 识别失败渠道为：{}, 开始使用其他渠道进行重新识别，剩余支持渠道有：{}", dto.getSeq(), response.getTranslatorName(), JSON.toJSONString(filterEndList));

        //遍历翻译直到得到成功结果
        for (TranslatorNameEnum translatorName : filterEndList) {
            ChannelResponseModel reResponse = baseComponentV2.translate(request.toBuilder().translator(translatorName).build());
            log.info("【「ASR」】音频重新识别[{}] -> 机器seq:{}, 渠道返回结果为：{}, ", response.getTranslatorName(), tag, reResponse.logData());
            //保存二次翻译日志
            baseComponentV2.saveBasicsLog(bindDTO.getIp(), SnowFlake.nextId() + "", request, response, reResponse.getTime());
            //如果得到成功的结果，结束该循环体
            if (Boolean.TRUE.equals(reResponse.getSuccess())) {
                response.setSuccess(reResponse.getSuccess());
                response.setTranslatorName(response.getTranslatorName());
                response.setMsg(reResponse.getMsg());
                response.setText(reResponse.getText());
                return;
            }
        }
    }

    /**
     * asr异步预热
     *
     * @param dto     消息实体
     * @param bindDTO ws服务绑定数据实体
     */
    public ASRWarmUpModel asrWarmUp(BaseModel dto, WsMessageBindDTO bindDTO) {
        ASRWarmUpModel warmUpModel = JSONObject.parseObject(dto.getData().toString(), ASRWarmUpModel.class);
        Integer fromId = warmUpModel.getFromId();
        Integer toId = warmUpModel.getToId();
        log.info("【ASR_WARM_UP】ASR预热 -> fromId:{}, toId:{}", warmUpModel.getFromId(), warmUpModel.getToId());
        TranslatorNameEnum translatorName = translatorElection.election(
                bindDTO.getDeviceTag()
                , TranslationModeEnum.ASR
                , fromId
                , warmUpModel.getToId()
                , null
        );
        if (TranslatorNameEnum.WANGYOU.equals(translatorName)) return warmUpModel;
        //如果存在该语种的音频并且缓存中不存在已预热标记，才进行预热
        Boolean fromHasKey = channelASRWarmUpDataCache.exist(TranslationModeEnum.ASR, fromId);
        Boolean toHasKey = channelASRWarmUpDataCache.exist(TranslationModeEnum.ASR, toId);
        warmUp(dto.getSeq(), fromHasKey, translatorName, fromId, warmUpModel, bindDTO);
        warmUp(dto.getSeq(), toHasKey, translatorName, toId, warmUpModel, bindDTO);
        warmUpModel.setData("OK");
        return warmUpModel;
    }

    private void warmUp(String tag, Boolean hasKey, TranslatorNameEnum translatorName, Integer id, ASRWarmUpModel asrWarmUpModel, WsMessageBindDTO bindDTO) {
        if (Boolean.TRUE.equals(hasKey) && channelASRPreheatTimeCache.setNxAndExpire(translatorName, TranslationModeEnum.ASR, id)) {
            //获取预热数据
            String data = channelASRWarmUpDataCache.getData(TranslationModeEnum.ASR, id);
            //构建翻译请求参数
            TranslateRequestModel request = baseComponentV2.getTranslatorRequest(bindDTO.getIp(), bindDTO.getDeviceTag(), tag, asrWarmUpModel.getFromId(), asrWarmUpModel.getToId(), translatorName)
                    .toBuilder()
                    .translationMode(TranslationModeEnum.ASR)
                    .audioFormat(AudioFormatEnum.PCM)
                    .data(Base64.getDecoder().decode(data))
                    .build();
            ChannelResponseModel response = baseComponentV2.translate(request);
            log.info("【「ASR」】开始预热[{}] -> 渠道返回结果为：{}, ", translatorName, response.logData());
        }
    }
}
