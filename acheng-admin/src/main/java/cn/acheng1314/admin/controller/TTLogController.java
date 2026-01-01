package cn.acheng1314.admin.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.*;
import cn.acheng1314.trans.feign.RemoteTtLogApi;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 文本翻译
 */
@RestController
@Api(tags = "TT日志")
@RequestMapping("/log/tt")
@AllArgsConstructor
public class TTLogController {

    private final RemoteTtLogApi remoteTtLogApi;


    @SneakyThrows
    @ApiOperation(value = "修改tt日志", httpMethod = "POST")
    @PostMapping("/update")
    @ResponseBody
    public ResponseWrap update(@Validated @RequestBody UpdateTTLogDTO dto) {
        return remoteTtLogApi.update(dto);
    }

    @SneakyThrows
    @ApiOperation(value = "删除tt日志", httpMethod = "POST")
    @PostMapping("/del")
    @ResponseBody
    public ResponseWrap del(@Validated @RequestBody DelTTLogDTO dto) {
        return remoteTtLogApi.del(dto);
    }

    @ApiOperation(value = "tt日志列表", httpMethod = "POST")
    @PostMapping("/page")
    @ResponseBody
    public ResponseWrap listByPage(@Validated @RequestBody TTLogPageDTO dto) {
        return remoteTtLogApi.listByPage(dto);
    }


    @ApiOperation(value = "根据ID查tt日志", httpMethod = "POST")
    @PostMapping("/getById")
    @ResponseBody
    public ResponseWrap getById(@Validated @RequestBody TransTTLogGetDTO dto) {
        return remoteTtLogApi.getById(dto);
    }

}
