package cn.acheng1314.device.factory.impl;

import acheng1314.cn.exceptions.ValidFailedException;
import acheng1314.cn.util.SnowFlake;
import acheng1314.cn.util.StringUtils;
import acheng1314.cn.util.WavUtil;
import acheng1314.cn.util.okhttp.HttpMethod;
import acheng1314.cn.util.okhttp.OkUtil;
import cn.acheng1314.aliyun.OSSClient;
import cn.acheng1314.aliyun.enums.OSSBucketEnum;
import cn.acheng1314.aliyun.enums.OSSYunJiSpeechFolderEnum;
import cn.acheng1314.aliyun.model.OSSUrlGetRequestParams;
import cn.acheng1314.device.entity.Device;
import cn.acheng1314.device.service.IDeviceService;
import cn.acheng1314.region.dto.GetRegionDTO;
import cn.acheng1314.region.feign.RemoteProviderApi;
import cn.acheng1314.region.vo.ServiceProviderVO;
import cn.acheng1314.trans.feign.RemotePropertyApi;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;

/**
 * 页面分享
 */
@Component
public class CloudFileShareComponent {

    @Autowired
    private IDeviceService deviceService;

    @Autowired
    private RemoteProviderApi remoteProviderApi;

    public String convert2WavAndUpload(String deviceTag, String audioUrl) {

        if (StringUtils.isEmpty(audioUrl)) {
            return null;
        }

        if (audioUrl.contains(".wav")) {
            return audioUrl;
        }

        Device device = deviceService.getOne(Wrappers.<Device>lambdaQuery().eq(Device::getTag, deviceTag));
        if (null == device) {
            throw new ValidFailedException("设备信息不存在");
        }

        ServiceProviderVO providerVO = remoteProviderApi.getProviderByRegionId(GetRegionDTO.builder().regionId(device.getRegionId()).build()).getData();
        if (null == providerVO) {
            throw new ValidFailedException("渠道配置信息不存在");
        }

        byte[] bytes = OkUtil.instance(audioUrl).method(HttpMethod.GET).executeBytes();

        if (null == bytes) {
            throw new ValidFailedException("音频下载失败");
        }

        byte[] wav = WavUtil.buildWav(bytes, 16000);

        OSSClient ossClient = OSSClient.Builder(OSSBucketEnum.YJ_SPEECH_HK, providerVO.getOss());
        String key = SnowFlake.nextStrId()+".wav";
        return ossClient.put(OSSYunJiSpeechFolderEnum.VOICE, key, new ByteArrayInputStream(wav), wav.length, "stream")
                .url(OSSUrlGetRequestParams.builder()
                        .key(key)
                        .folder(OSSYunJiSpeechFolderEnum.VOICE)
                        .time(30)
                        .shutDown(Boolean.TRUE)
                        .build());
    }

//    public static void main(String[] args) {
//        byte[] bytes = OkUtil.instance("http://yunji-speech-hk.oss-cn-hongkong.aliyuncs.com/voice/269993513167355904.pcm").method(HttpMethod.GET).executeBytes();
//
//        byte[] wav = WavUtil.buildWav(bytes, 16000);
//
//        OSSClient ossClient = OSSClient.Builder(OSSBucketEnum.YJ_SPEECH_HK, "http://oss-accelerate.aliyuncs.com");
//
//        String key = SnowFlake.nextStrId();
//
//        ossClient.put(OSSYunJiSpeechFolderEnum.VOICE, key+".wav", new ByteArrayInputStream(wav), wav.length, "stream");
//
//        System.out.println(key);
//
//    }

}
