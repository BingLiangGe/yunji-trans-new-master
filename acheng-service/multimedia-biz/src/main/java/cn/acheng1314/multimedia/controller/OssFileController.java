package cn.acheng1314.multimedia.controller;

import acheng1314.cn.model.ResponseWrap;
import acheng1314.cn.util.Pcm2Wav;
import acheng1314.cn.util.SnowFlake;
import cn.acheng1314.aliyun.OSSClient;
import acheng1314.cn.constants.AliYunConstants;
import cn.acheng1314.aliyun.enums.OSSBucketEnum;
import cn.acheng1314.aliyun.enums.OSSYunJiSpeechFolderEnum;
import cn.acheng1314.aliyun.model.OSSUrlGetRequestParams;
import cn.acheng1314.aliyun.sts.StsRequest;
import cn.acheng1314.aliyun.sts.StsResponse;
import cn.acheng1314.device.dto.GetDeviceByTagDTO;
import cn.acheng1314.device.entity.Device;
import cn.acheng1314.device.feign.RemoteDeviceApi;
import cn.acheng1314.multimedia.dto.OssFileDTO;
import cn.acheng1314.multimedia.dto.OssFileSTSDTO;
import cn.acheng1314.region.dto.GetRegionDTO;
import cn.acheng1314.region.feign.RemoteProviderApi;
import cn.acheng1314.region.vo.ServiceProviderVO;
import lombok.SneakyThrows;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.io.*;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("oss/file")
public class OssFileController {

    @Autowired
    private RemoteProviderApi remoteProviderApi;

    @Autowired
    private RemoteDeviceApi remoteDeviceApi;

    /**
     * 请求头必须是 （Content-Type：application/octet-stream），（x-oss-meta-author：yunji）
     *
     * @param dto
     * @return
     */
    @SneakyThrows
    @PostMapping("getUploadUrl")
    public ResponseWrap uploadUrl(@RequestBody OssFileDTO dto) {

        String fileSuffix = dto.getFileSuffix();
        String key;
        if (StringUtils.isNotBlank(fileSuffix)) {
            key = SnowFlake.nextId() + dto.getFileSuffix();
        } else {
            key = SnowFlake.nextId() + "";
        }
        OSSYunJiSpeechFolderEnum folder = OSSYunJiSpeechFolderEnum.getFolder(dto.getFileType());

        String ossUrl = getOssUrl(dto);

        OSSClient ossClient = OSSClient.Builder(OSSBucketEnum.YJ_SPEECH_HK, ossUrl);
        //获取上传地址
        URL uploadUrl = ossClient.uploadUrl(folder, key);

        //基础地址+bucket+文件名
        String filePath = ossClient.url(OSSUrlGetRequestParams.builder()
                .folder(folder)
                .key(key)
                .shutDown(Boolean.TRUE)
                .build());
        Map<String, String> result = new HashMap<>();
        result.put("uploadUrl", uploadUrl.toString());
        result.put("filePath", filePath);
        result.put("folder", folder.getName());
        result.put("key", key);
        return ResponseWrap.instance().ok(result);
    }

    @PostMapping("/getSTS")
    public ResponseWrap<OssFileSTSDTO> getSTS(@Valid @RequestBody OssFileDTO dto){
        OSSYunJiSpeechFolderEnum folder = OSSYunJiSpeechFolderEnum.getFolder(dto.getFileType());

        String ossUrl = getOssUrl(dto);
        StsResponse stsResponse = OSSClient.ossToken(StsRequest.createDefault());
        if (stsResponse == null){
            return ResponseWrap.<OssFileSTSDTO>instance().initHttpCode(HttpStatus.BAD_REQUEST, "获取失败");
        }
        OssFileSTSDTO ossFileSTSDTO = new OssFileSTSDTO();
        ossFileSTSDTO.setAccessKeyId(stsResponse.getAccessKeyId());
        ossFileSTSDTO.setAccessKeySecret(stsResponse.getAccessKeySecret());
        ossFileSTSDTO.setRequestId(stsResponse.getRequestId());
        ossFileSTSDTO.setSecurityToken(stsResponse.getSecurityToken());
        ossFileSTSDTO.setFolder(folder.getName());
        ossFileSTSDTO.setOssUrl(ossUrl);
        ossFileSTSDTO.setBucket(OSSBucketEnum.YJ_SPEECH_HK.getName());
        return ResponseWrap.<OssFileSTSDTO>instance().ok(ossFileSTSDTO);
    }

    private String getOssUrl(OssFileDTO dto){
        //赋予默认的OSS地址
        String ossUrl = AliYunConstants.ossEndpoint;

        //获取服务商提供的OSS地址
        if (StringUtils.isNotBlank(dto.getDeviceTag())) {
            Device device = remoteDeviceApi.getDeviceByTag(GetDeviceByTagDTO.builder().deviceTag(dto.getDeviceTag()).build()).getData();
            ServiceProviderVO providerVO = remoteProviderApi.getProviderByRegionId(GetRegionDTO.builder().regionId(device.getRegionId()).build()).getData();
            ossUrl = providerVO.getOss();
        }
        return ossUrl;
    }

    public static void main(String[] args) throws FileNotFoundException {
        File file = new File("/Users/apple/Desktop/音频/file.pcm");
        OSSClient ossClient = OSSClient.Builder(OSSBucketEnum.YJ_SPEECH_HK, "http://oss-accelerate.aliyuncs.com");
//        ossClient.put(OSSYunJiSpeechFolderEnum.VOICE_TTS, new FileInputStream(file));
        ossClient.put(OSSYunJiSpeechFolderEnum.VOICE, "test.pcm", new FileInputStream(file));
        String url = ossClient.url(OSSUrlGetRequestParams.builder().key("test.pcm").folder(OSSYunJiSpeechFolderEnum.VOICE).shutDown(Boolean.TRUE).build());

        System.out.println(url);
    }

}
