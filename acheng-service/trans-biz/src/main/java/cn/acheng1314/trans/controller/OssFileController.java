package cn.acheng1314.trans.controller;

import acheng1314.cn.constants.AliYunConstants;
import acheng1314.cn.model.ResponseWrap;
import acheng1314.cn.util.SnowFlake;
import cn.acheng1314.aliyun.OSSClient;
import cn.acheng1314.aliyun.enums.OSSBucketEnum;
import cn.acheng1314.aliyun.enums.OSSYunJiSpeechFolderEnum;
import cn.acheng1314.aliyun.model.OSSUrlGetRequestParams;
import cn.acheng1314.device.dto.GetDeviceByTagDTO;
import cn.acheng1314.device.entity.Device;
import cn.acheng1314.device.feign.RemoteDeviceApi;
import cn.acheng1314.multimedia.dto.OssFileDTO;
import cn.acheng1314.multimedia.feign.RemoteOssFileApi;
import cn.acheng1314.region.dto.GetRegionDTO;
import cn.acheng1314.region.feign.RemoteProviderApi;
import cn.acheng1314.region.vo.ServiceProviderVO;
import lombok.SneakyThrows;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URL;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("oss/file")
public class OssFileController {

    @Autowired
    private RemoteOssFileApi remoteOssFileApi;

    /**
     * 请求头必须是 （Content-Type：application/octet-stream），（x-oss-meta-author：yunji）
     *
     * @param dto
     * @return
     */
    @SneakyThrows
    @PostMapping("getUploadUrl")
    public ResponseWrap<Map<String, String>> uploadUrl(@RequestBody OssFileDTO dto) {
        return remoteOssFileApi.uploadUrl(dto);
    }

}
