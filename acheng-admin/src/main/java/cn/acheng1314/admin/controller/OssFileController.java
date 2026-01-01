package cn.acheng1314.admin.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.multimedia.dto.OssFileDTO;
import cn.acheng1314.multimedia.feign.RemoteOssFileApi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping("oss/file")
@RestController
public class OssFileController {

    @Autowired
    private RemoteOssFileApi remoteOssFileApi;

    @PostMapping("getUploadUrl")
    public ResponseWrap getUploadUrl(@RequestBody OssFileDTO dto){
        return remoteOssFileApi.uploadUrl(dto);
    }
}
