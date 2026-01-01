package cn.acheng1314.trans.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.*;
import cn.acheng1314.trans.entity.TransTtsLog;
import cn.acheng1314.trans.service.ITransTtsLogService;
import cn.acheng1314.trans.vo.TransTtLogVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * tts日志
 */
@RestController
@Api(tags = "tts日志")
@RequestMapping("/log/tts")
public class TtsLogController {

    @Autowired
    private ITransTtsLogService transTtsLogService;

    @SneakyThrows
    @ApiOperation(value = "添加tts日志", httpMethod = "POST")
    @PostMapping("/add")
    @ResponseBody
    public ResponseWrap<Boolean> add(@Validated @RequestBody TransTtsLogDTO dto) {
        if (null == dto.getId()) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "添加失败id不能为空！");
        }
        return transTtsLogService.add(dto);

    }

    @SneakyThrows
    @ApiOperation(value = "修改tts日志", httpMethod = "POST")
    @PostMapping("/update")
    @ResponseBody
    public ResponseWrap<Boolean> update(@Validated @RequestBody UpdateTtsLogDTO dto) {
        if (null == dto.getId()) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "修改失败,修改id不能为空！");
        }

        return transTtsLogService.update(dto);

    }

    @SneakyThrows
    @ApiOperation(value = "删除TTS日志", httpMethod = "POST")
    @PostMapping("/del")
    @ResponseBody
    public ResponseWrap<Boolean> del(@Validated @RequestBody DelTTSLogDTO dto) {
        if (CollectionUtils.isEmpty(dto.getIds())) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "删除失败，删除应有ID！");
        }
        return transTtsLogService.del(dto);


    }

    @ApiOperation(value = "TTS 日志列表", httpMethod = "POST")
    @PostMapping("/page")
    @ResponseBody
    public ResponseWrap<PageVo<TransTtLogVO>> listByPage(@Validated @RequestBody TtsLogPageDTO dto) {
        return transTtsLogService.getPageList(dto);
    }


    @ApiOperation(value = "根据ID查tts日志", httpMethod = "POST")
    @PostMapping("/getById")
    @ResponseBody
    public ResponseWrap<TransTtsLog>  getById(@Validated @RequestBody TransTTLogGetDTO dto) {
        return transTtsLogService.getById(dto);
    }

}
