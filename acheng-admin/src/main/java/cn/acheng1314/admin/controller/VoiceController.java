package cn.acheng1314.admin.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.voice.VoiceBuyInfoPageDTO;
import cn.acheng1314.device.dto.voice.VoiceUseLogPageDTO;
import cn.acheng1314.device.feign.RemoteVoiceApi;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Api(tags = "语音查询")
@RequestMapping("/voice")
public class VoiceController {

    @Autowired
    private RemoteVoiceApi remoteVoiceApi;

    @ApiOperation(value = "分页查询语音包购买记录")
    @PostMapping("/buy/page")
    public ResponseWrap buyPage(@Validated @RequestBody VoiceBuyInfoPageDTO dto) {
        return remoteVoiceApi.buyPage(dto);
    }

    /**
     * 分页查询语音使用记录
     *
     * @param dto
     * @return
     */
    @ApiOperation(value = "分页查询语音使用记录")
    @PostMapping("/log/page")
    public ResponseWrap logPage(@Validated @RequestBody VoiceUseLogPageDTO dto) {
        return remoteVoiceApi.logPage(dto);
    }

}
