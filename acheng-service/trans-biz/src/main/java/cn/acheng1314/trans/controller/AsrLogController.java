package cn.acheng1314.trans.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.*;
import cn.acheng1314.trans.entity.TransAsrLog;
import cn.acheng1314.trans.service.ITransAsrLogService;
import cn.acheng1314.trans.vo.TransTtLogVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@Api(tags = "asr日志")
@RequestMapping("/log/asr")
public class AsrLogController {

    @Autowired
    private ITransAsrLogService transAsrLogService;

    @SneakyThrows
    @ApiOperation(value = "添加日志", httpMethod = "POST")
    @PostMapping("/add")
    @ResponseBody
    public ResponseWrap<Boolean> add(@Validated @RequestBody TransAsrLogDTO dto) {
        if (null == dto.getId()) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "添加失败id不能为空！");
        }
        return transAsrLogService.add(dto);

    }

    @SneakyThrows
    @ApiOperation(value = "修改日志", httpMethod = "POST")
    @PostMapping("/update")
    @ResponseBody
    public ResponseWrap<Boolean> update(@Validated @RequestBody UpdateTransAsrLogDTO dto) {
        if (null == dto.getId()) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "修改失败,修改id不能为空！");
        }

        return transAsrLogService.update(dto);

    }

    @SneakyThrows
    @ApiOperation(value = "删除Asr日志", httpMethod = "POST")
    @PostMapping("/del")
    @ResponseBody
    public ResponseWrap<Boolean> del(@Validated @RequestBody DelAsrLogDTO dto) {
        if (CollectionUtils.isEmpty(dto.getIds())) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "删除失败，删除应有ID！");
        }
        return transAsrLogService.del(dto);


    }

    @ApiOperation(value = "ASR 日志列表", httpMethod = "POST")
    @PostMapping("/page")
    @ResponseBody
    public ResponseWrap<PageVo<TransTtLogVO>> listByPage(@Validated @RequestBody AsrLogPageDTO dto) {
        return transAsrLogService.getPageList(dto);
    }


    @ApiOperation(value = "根据ID查asr日志", httpMethod = "POST")
    @PostMapping("/getById")
    @ResponseBody
    public ResponseWrap<TransAsrLog> getById(@Validated @RequestBody TransASRLogGetDTO dto) {
        return transAsrLogService.getById(dto);
    }

}
