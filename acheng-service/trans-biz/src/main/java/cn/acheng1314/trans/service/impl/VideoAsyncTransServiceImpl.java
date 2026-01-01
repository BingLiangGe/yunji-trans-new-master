package cn.acheng1314.trans.service.impl;

import acheng1314.cn.exceptions.ValidFailedException;
import acheng1314.cn.model.ResponseWrap;
import acheng1314.cn.util.SnowFlake;
import acheng1314.cn.util.StringUtils;
import cn.acheng1314.aliyun.OSSClient;
import cn.acheng1314.aliyun.enums.OSSBucketEnum;
import cn.acheng1314.aliyun.enums.OSSYunJiSpeechFolderEnum;
import cn.acheng1314.aliyun.model.OSSUrlGetRequestParams;
import cn.acheng1314.region.dto.GetRegionDTO;
import cn.acheng1314.region.feign.RemoteProviderApi;
import cn.acheng1314.region.vo.ServiceProviderVO;
import cn.acheng1314.trans.components.VideoAsyncTransComponent;
import cn.acheng1314.trans.config.DefaultRegion;
import cn.acheng1314.trans.dto.VideoAsyncTransCreateDTO;
import cn.acheng1314.trans.dto.VideoAsyncTransQueryDTO;
import cn.acheng1314.trans.dto.VideoAsyncTransCreateSubDTO;
import cn.acheng1314.trans.enums.VideoAsyncStatusEnum;
import cn.acheng1314.trans.service.IVideoAsyncTransService;
import cn.acheng1314.trans.translation.common.constants.RedisPrefixKey;
import cn.acheng1314.trans.vo.VideoAsyncTransVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service("videoAsyncTransService")
public class VideoAsyncTransServiceImpl implements IVideoAsyncTransService {

    @Autowired
    private VideoAsyncTransComponent videoAsyncTransComponent;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private RemoteProviderApi remoteProviderApi;

    @Autowired
    private DefaultRegion defaultRegion;


    @Override
    public String createTask(VideoAsyncTransCreateDTO dto) {

        String orderNo = SnowFlake.nextStrId();

        String asyncStatusKey = RedisPrefixKey.getVideoAsyncStatus(dto.getUserAccount() + "_" + orderNo + "_" + dto.getLangId());

        //状态保存30天
        redisTemplate.opsForValue().set(asyncStatusKey, VideoAsyncStatusEnum.DOING.name(), 30 * 60 * 24, TimeUnit.SECONDS);

        return orderNo;
    }

    @Async
    @Override
    public void startTask(VideoAsyncTransCreateDTO dto, String orderNo) {
//        TranslatorNameEnum translatorName = translatorElection.election(defaultRegion.getDeviceTag(), TranslationModeEnum.ASR, dto.getLangId(), dto.getLangId(), dto.getFileType());
        String key = dto.getUserAccount() + "_" + orderNo + "_" + dto.getLangId();
        try {

            ByteArrayInputStream inputStream = videoAsyncTransComponent.asyncTrans(defaultRegion.getDeviceTag(), orderNo, dto.getUserAccount(), dto.getLangId(), null, dto.getOssUrl());

            OSSClient ossClient = getOssClient(defaultRegion.getRegionId());


            ossClient.put(OSSYunJiSpeechFolderEnum.VIDEO_ASYNC_FILE, key+".xml", inputStream);

            redisTemplate.opsForValue().set(RedisPrefixKey.getVideoAsyncStatus(key), VideoAsyncStatusEnum.SUCCESS.name(), 30 * 60 * 24, TimeUnit.SECONDS);


        } catch (Exception e) {
            log.error("", e);
            redisTemplate.opsForValue().set(RedisPrefixKey.getVideoAsyncStatus(key), VideoAsyncStatusEnum.FAIL.name(), 30 * 60 * 24, TimeUnit.SECONDS);
        }
    }

    @Override
    public VideoAsyncTransVO queryTask(VideoAsyncTransQueryDTO dto) {

        String status = redisTemplate.opsForValue().get(RedisPrefixKey.getVideoAsyncStatus(dto.getUserAccount() + "_" + dto.getOrderNo() + "_" + dto.getLangId()));

        VideoAsyncTransVO result = new VideoAsyncTransVO();
        if (StringUtils.isEmpty(status)){
            result.setStatus(VideoAsyncStatusEnum.FAIL.name());
            return result;
        }

        if (!VideoAsyncStatusEnum.SUCCESS.name().equalsIgnoreCase(status)) {
            result.setStatus(status);
            return result;
        }

        OSSClient ossClient = getOssClient(defaultRegion.getRegionId());

        String key = dto.getUserAccount() + "_" + dto.getOrderNo() + "_" + dto.getLangId();

        String url = ossClient
                .url(OSSUrlGetRequestParams.builder()
                        .folder(OSSYunJiSpeechFolderEnum.VIDEO_ASYNC_FILE)
                        .key(key+".xml")
                        .build());

        String fileSize = redisTemplate.opsForValue().get(RedisPrefixKey.getVideoAsyncFileSize(dto.getUserAccount() + "_" + dto.getOrderNo() + "_" + dto.getLangId()));

        result.setStatus(VideoAsyncStatusEnum.SUCCESS.name());
        result.setFileSize(fileSize);
        result.setOssUrl(url);
        result.setKey(key);
        return result;
    }

    @Override
    public void createSubTask(VideoAsyncTransCreateSubDTO dto) {

        String key = dto.getUserAccount() + "_" + dto.getOrderNo() + "_" + dto.getTargetLangId();

        redisTemplate.opsForValue().set(RedisPrefixKey.getVideoAsyncStatus(key), VideoAsyncStatusEnum.DOING.name(), 30 * 60 * 24, TimeUnit.SECONDS);

    }

    @Async
    @Override
    public void startSubTask(VideoAsyncTransCreateSubDTO dto) {
        ByteArrayInputStream inputStream = videoAsyncTransComponent.asyncSubTrans(dto.getOrderNo(), dto.getOssUrl(), dto.getSourceLangId(), dto.getTargetLangId(), defaultRegion.getDeviceTag(), dto.getUserAccount());
        String key = dto.getUserAccount() + "_" + dto.getOrderNo() + "_" + dto.getTargetLangId();
        OSSClient ossClient = getOssClient(defaultRegion.getRegionId());
        ossClient.put(OSSYunJiSpeechFolderEnum.VIDEO_ASYNC_FILE, key+".xml", inputStream);
        redisTemplate.opsForValue().set(RedisPrefixKey.getVideoAsyncStatus(key), VideoAsyncStatusEnum.SUCCESS.name(), 30 * 60 * 24, TimeUnit.SECONDS);
    }

    private OSSClient getOssClient(Integer regionId) throws ValidFailedException {
        ResponseWrap<ServiceProviderVO> providerByRegionId = remoteProviderApi.getProviderByRegionId(GetRegionDTO.builder().regionId(regionId).build());
        if (!Objects.equals(providerByRegionId.getCode(), HttpStatus.OK.value())) {
            throw new ValidFailedException(providerByRegionId.getMsg());
        }

        ServiceProviderVO provider = providerByRegionId.getData();
        if (null == provider) {
            throw new ValidFailedException("服务商信息不存在");
        }

        return OSSClient.Builder(OSSBucketEnum.YJ_SPEECH_HK, provider.getOss());
    }
}
