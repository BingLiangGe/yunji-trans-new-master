package com.yunji.controller;

import cn.acheng1314.aliyun.OSSClient;
import cn.acheng1314.aliyun.sts.StsRequest;
import com.yunji.common.vo.ResultVO;
import com.yunji.utils.ResultUtil;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
@Api(tags = "阿里OSS")
@RequestMapping("/oss")
public class OssController {

    @GetMapping("/getAliOssToken")
    public ResponseEntity<ResultVO> getAliOssToken() {
        return ResponseEntity.ok(ResultUtil.success(OSSClient.ossToken(StsRequest.createDefault())));
    }
}
