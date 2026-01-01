package cn.acheng1314.trans.websoket.v2.service.impl.translate;

import cn.acheng1314.aliyun.OSSClient;
import cn.acheng1314.aliyun.enums.OSSBucketEnum;
import cn.acheng1314.aliyun.enums.OSSYunJiSpeechFolderEnum;
import cn.acheng1314.baidu.utils.MD5;
import cn.acheng1314.device.dto.GetDeviceByTagDTO;
import cn.acheng1314.device.entity.Device;
import cn.acheng1314.device.feign.RemoteDeviceApi;
import cn.acheng1314.natives.components.OpusComponent;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.region.dto.GetRegionDTO;
import cn.acheng1314.region.feign.RemoteProviderApi;
import cn.acheng1314.region.vo.ServiceProviderVO;
import cn.acheng1314.trans.cache.ChannelCache;
import cn.acheng1314.trans.dto.WsMessageBindDTO;
import cn.acheng1314.trans.dto.ws.BaseModel;
import cn.acheng1314.trans.dto.ws.CWModel;
import cn.acheng1314.trans.dto.ws.TTModel;
import cn.acheng1314.trans.dto.ws.TTSModel;
import cn.acheng1314.trans.entity.TransChannel;
import cn.acheng1314.trans.entity.TransCommonResult;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.service.ITransCommonResultService;
import cn.acheng1314.trans.translation.common.model.ChannelResponseModel;
import cn.acheng1314.trans.websoket.v2.component.BaseComponentV2;
import cn.acheng1314.trans.websoket.v2.component.TranslateComponentV2;
import cn.acheng1314.trans.websoket.v2.service.IMessageV2Service;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/6/1 11:34
 */
@Slf4j
@Service
public class CommonWordsMessageV2ServiceImpl implements IMessageV2Service {

    @Autowired
    private BaseComponentV2 baseComponentV2;

    @Autowired
    private ChannelCache channelCache;

    @Autowired
    private TranslateComponentV2 translateComponentV2;

    @Autowired
    private ITransCommonResultService transCommonResultService;

    @Autowired
    private RemoteDeviceApi remoteDeviceApi;

    @Autowired
    private RemoteProviderApi remoteProviderApi;


    @Override
    public void processMessage(Session session, BaseModel baseModel, WsMessageBindDTO bindDTO) {
        CWModel cwModel = JSONObject.parseObject(baseModel.getData().toString(), CWModel.class);

        //记录原文本内容
        String sourceText = cwModel.getData();

        //生成md5主键
        String md5sourceText = MD5.MD5Encode(sourceText).substring(8, 28);

        //文件名-数据库主键
        String fileName = String.format("%d-%d-%s", cwModel.getFromId(), cwModel.getToId(), md5sourceText);

        log.info("【CW】查询常用语翻译 -> id:{}, sourceText:{}, fromId:{}, toId:{}", fileName, sourceText, cwModel.getFromId(), cwModel.getToId());

        Device device = remoteDeviceApi.getDeviceByTag(GetDeviceByTagDTO.builder().deviceTag(bindDTO.getDeviceTag()).build()).getData();
        ServiceProviderVO providerVO = remoteProviderApi.getProviderByRegionId(GetRegionDTO.builder().regionId(device.getRegionId()).build()).getData();

        //查询是否已经存在常用语返回
        TransCommonResult result = transCommonResultService.getOne(Wrappers.<TransCommonResult>lambdaQuery().eq(TransCommonResult::getId, fileName));

        OSSClient ossClient = OSSClient.Builder(OSSBucketEnum.YJ_SPEECH_HK, providerVO.getOss());

        // 如果常用语已经存在当前翻译结果，直接返回当前的tts音频流给前端
        if (null != result && ossClient.exist(OSSYunJiSpeechFolderEnum.COMMON_WORDS, fileName + ".".concat(result.getAudioFormat()))) {
            log.info("【CW】常用语已存在翻译结果,直接返回给客户端 -> {}", JSON.toJSONString(result));
            exists(result, session, baseModel, cwModel, ossClient);
            return;
        }

        log.info("【CW】常用语不存在翻译结果, 即将进入【TS】组合翻译服务获取翻译结果...");
        //翻译通道翻译结果
        ChannelResponseModel response = translateComponentV2.ts(session, baseModel, bindDTO);

        //封装存库参数
        TransChannel transChannel = channelCache.getTransChannel(response.getTranslatorName());
        TransCommonResult transCommonResult = new TransCommonResult();
        transCommonResult.setTransContent(sourceText);
        transCommonResult.setToId(cwModel.getToId());
        transCommonResult.setFromId(cwModel.getFromId());
        transCommonResult.setAudioFormat(transChannel.getTtsAudioFormat());
        transCommonResult.setAudioRate(transChannel.getTtsAudioRate());
        transCommonResult.setResultTxt(response.getText());
        transCommonResult.setResultUrl(OSSYunJiSpeechFolderEnum.COMMON_WORDS.getName() + fileName + ".".concat(transChannel.getTtsAudioFormat()));
        transCommonResult.setId(fileName);
        //存库,上传OSS
        if (transCommonResultService.save(transCommonResult)) {
            ossClient.put(OSSYunJiSpeechFolderEnum.COMMON_WORDS, fileName + ".".concat(transChannel.getTtsAudioFormat()), new ByteArrayInputStream(response.getVoice()))
                    .shutDown();
        }
    }

    /**
     * 如果已经存在常用语翻译结果
     *
     * @param result  已经存在的常用语翻译结果
     * @param session 用户session
     * @param dto     返回对象
     */
    @SneakyThrows
    private void exists(TransCommonResult result, Session session, BaseModel dto, CWModel cwModel, OSSClient ossClient) {
        //推送tt结果
        TTModel tt = TTModel.builder(cwModel.getFromId(), cwModel.getToId(), result.getResultTxt().replaceAll("&#39;", "'"));
        dto.setData(tt);
        session.sendText(JSON.toJSONString(dto));
        //从OSS获取当前的音频流文件
        byte[] byteArray = ossClient.getByteArray(result.getResultUrl(), true);

        //设置tts返回信息
        cwModel.setStep(TranslationModeEnum.TTS.name());
        TTSModel ttsModel = JSON.parseObject(JSON.toJSONString(cwModel), TTSModel.class);
        baseComponentV2.setTTSAudioInfo(result.getAudioFormat(), result.getAudioRate(), ttsModel);
        //推送tts返回信息
        OpusComponent.notify(byteArray, baseComponentV2.ttsOpusListener(session, dto, ttsModel), ttsModel.getIsCompress());
    }
}
