package cn.acheng1314.admin.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.*;
import cn.acheng1314.trans.entity.TransAsrLog;
import cn.acheng1314.trans.feign.RemoteAsrLogApi;
import cn.acheng1314.trans.vo.TransTtLogVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.http.HttpStatus;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@Api(tags = "asr日志")
@RequestMapping("/log/asr")
@AllArgsConstructor
public class AsrLogController {

    private final RemoteAsrLogApi remoteAsrLogApi;


    @SneakyThrows
    @ApiOperation(value = "修改日志", httpMethod = "POST")
    @PostMapping("/update")
    @ResponseBody
    public ResponseWrap<Boolean> update(@Validated @RequestBody UpdateTransAsrLogDTO dto) {
        if (null == dto.getId()) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "修改失败,修改id不能为空！");
        }
        return remoteAsrLogApi.update(dto);

    }

    @SneakyThrows
    @ApiOperation(value = "删除Asr日志", httpMethod = "POST")
    @PostMapping("/del")
    @ResponseBody
    public ResponseWrap<Boolean> del(@Validated @RequestBody DelAsrLogDTO dto) {
        if (CollectionUtils.isEmpty(dto.getIds())) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "删除失败，删除应有ID！");
        }
        return remoteAsrLogApi.del(dto);

    }

    @ApiOperation(value = "ASR 日志列表", httpMethod = "POST")
    @PostMapping("/page")
    @ResponseBody
    public ResponseWrap<PageVo<TransTtLogVO>> listByPage(@Validated @RequestBody AsrLogPageDTO dto) {
        return remoteAsrLogApi.listByPage(dto);
    }


    @ApiOperation(value = "根据ID查tts日志", httpMethod = "POST")
    @PostMapping("/getById")
    @ResponseBody
    public ResponseWrap<TransAsrLog> getById(@Validated @RequestBody TransTTLogGetDTO dto) {
        return remoteAsrLogApi.getById(dto);
    }

}
