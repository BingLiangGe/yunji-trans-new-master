package cn.acheng1314.admin.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.*;
import cn.acheng1314.trans.feign.RemoteTtsLogApi;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * tts日志
 */
@RestController
@Api(tags = "tts日志")
@RequestMapping("/log/tts")
@AllArgsConstructor
public class TtsLogController {

    private final RemoteTtsLogApi transTtsLogService;


    @SneakyThrows
    @ApiOperation(value = "修改tts日志", httpMethod = "POST")
    @PostMapping("/update")
    @ResponseBody
    public ResponseWrap update(@Validated @RequestBody UpdateTtsLogDTO dto) {
       return transTtsLogService.update(dto);
    }

    @SneakyThrows
    @ApiOperation(value = "删除TTS日志", httpMethod = "POST")
    @PostMapping("/del")
    @ResponseBody
    public ResponseWrap del(@Validated @RequestBody DelTTSLogDTO dto) {
        return transTtsLogService.del(dto);

    }

    @ApiOperation(value = "TTS 日志列表", httpMethod = "POST")
    @PostMapping("/page")
    @ResponseBody
    public ResponseWrap listByPage(@Validated @RequestBody TtsLogPageDTO dto) {
        return transTtsLogService.listByPage(dto);
    }


    @ApiOperation(value = "根据ID查tts日志", httpMethod = "POST")
    @PostMapping("/getById")
    @ResponseBody
    public ResponseWrap getById(@Validated @RequestBody TransTTLogGetDTO dto) {
        return transTtsLogService.getById(dto);
    }

}
