package cn.acheng1314.trans.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.*;
import cn.acheng1314.trans.entity.TransTtLog;
import cn.acheng1314.trans.service.ITransTtLogService;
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
 * 文本翻译
 */
@RestController
@Api(tags = "TT日志")
@RequestMapping("/log/tt")
public class TTLogController {

    @Autowired
    private ITransTtLogService transTtLogService;

    @SneakyThrows
    @ApiOperation(value = "添加TT日志", httpMethod = "POST")
    @PostMapping("/add")
    @ResponseBody
    public ResponseWrap<Boolean> add(@Validated @RequestBody TransTTLogDTO dto) {
        if (null == dto.getId()) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "添加失败id不能为空！");
        }
        return transTtLogService.add(dto);
    }

    @SneakyThrows
    @ApiOperation(value = "修改tt日志", httpMethod = "POST")
    @PostMapping("/update")
    @ResponseBody
    public ResponseWrap<Boolean> update(@Validated @RequestBody UpdateTTLogDTO dto) {
        if (null == dto.getId()) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "修改失败,修改id不能为空！");
        }

        return transTtLogService.update(dto);

    }

    @SneakyThrows
    @ApiOperation(value = "删除tt日志", httpMethod = "POST")
    @PostMapping("/del")
    @ResponseBody
    public ResponseWrap<Boolean> del(@Validated @RequestBody DelTTLogDTO dto) {
        if (CollectionUtils.isEmpty(dto.getIds())) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "删除失败，删除应有ID！");
        }
        return transTtLogService.del(dto);

    }

    @ApiOperation(value = "tt日志列表", httpMethod = "POST")
    @PostMapping("/page")
    @ResponseBody
    public ResponseWrap<PageVo<TransTtLogVO>> listByPage(@Validated @RequestBody TTLogPageDTO dto) {
        return transTtLogService.getPageList(dto);
    }


    @ApiOperation(value = "根据ID查tt日志", httpMethod = "POST")
    @PostMapping("/getById")
    @ResponseBody
    public ResponseWrap<TransTtLog> getById(@Validated @RequestBody TransTTLogGetDTO dto) {
        return transTtLogService.getById(dto);
    }

}
