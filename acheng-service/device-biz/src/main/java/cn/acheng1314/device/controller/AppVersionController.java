package cn.acheng1314.device.controller;


import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.*;
import cn.acheng1314.device.service.IAppLogService;
import cn.acheng1314.device.vo.AppLogVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * app更新相关信息
 *
 * @author cheng
 */
@RestController
@Slf4j
@RequestMapping("/app")
@Api("app版本更新控制器")
public class AppVersionController {

    @Autowired
    private IAppLogService appLogService;

    @PostMapping("/getAppUpdate")
    @ApiOperation("获取app升级信息")
    public ResponseWrap<List<AppLogVO>> getAppUpdate(@Validated @RequestBody GetAppUpdateDTO dto) {
        return appLogService.getAppUpdate(dto);
    }

    @PostMapping("/addUpdate")
    @ApiOperation("添加app升级信息")
    public ResponseWrap<Boolean> addUpdate(@Validated @RequestBody AddAppUpdateDTO dto) {
        return appLogService.addUpdate(dto);
    }

    @PostMapping("/updateAppLog")
    public ResponseWrap<Boolean> updateAppLog(@Validated @RequestBody UpdateAppUpdateDTO dto) {
        return appLogService.updateAppLog(dto);
    }

    @PostMapping("/delAppLog")
    public ResponseWrap<Boolean> delAppLog(@Validated @RequestBody DelAppUpdateDTO dto) {
        return appLogService.delAppLog(dto);
    }

    @PostMapping("/page")
    public ResponseWrap<PageVo<AppLogVO>> page(@Validated @RequestBody PageAppUpdateDTO dto) {
        return appLogService.getAppUpdatePage(dto);
    }

}
