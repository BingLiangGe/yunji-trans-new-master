package cn.acheng1314.app.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.multimedia.dto.OssFileDTO;
import cn.acheng1314.multimedia.dto.OssFileSTSDTO;
import cn.acheng1314.multimedia.feign.RemoteOssFileApi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("oss/file")
public class OssFileController {

    @Autowired
    private RemoteOssFileApi remoteOssFileApi;

    @PostMapping("/getUploadUrl")
    public ResponseWrap uploadUrl(@RequestBody OssFileDTO dto){
        return remoteOssFileApi.uploadUrl(dto);
    }

    @PostMapping("/getSTS")
    public ResponseWrap<OssFileSTSDTO> getSTS(@RequestBody OssFileDTO dto){
        return remoteOssFileApi.getSTS(dto);
    }
}
