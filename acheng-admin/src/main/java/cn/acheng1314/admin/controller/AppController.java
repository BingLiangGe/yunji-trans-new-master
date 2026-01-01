package cn.acheng1314.admin.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.AddAppUpdateDTO;
import cn.acheng1314.device.dto.DelAppUpdateDTO;
import cn.acheng1314.device.dto.PageAppUpdateDTO;
import cn.acheng1314.device.dto.UpdateAppUpdateDTO;
import cn.acheng1314.device.feign.RemoteAppApi;
import cn.acheng1314.device.vo.AppLogVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Api("app管理控制器")
@RestController
@RequestMapping("/app")
@AllArgsConstructor
public class AppController {

    public final RemoteAppApi remoteAppApi;

    @PostMapping("/addUpdate")
    @ApiOperation("添加app更新")
    ResponseWrap<Boolean> addUpdate(@Validated @RequestBody AddAppUpdateDTO dto) {
        return remoteAppApi.addUpdate(dto);
    }

    @PostMapping("/updateAppLog")
    @ApiOperation("修改app更新记录")
    ResponseWrap<Boolean> updateAppLog(@Validated @RequestBody UpdateAppUpdateDTO dto) {
        return remoteAppApi.updateAppLog(dto);
    }

    @PostMapping("/delAppLog")
    @ApiOperation("删除app更新")
    ResponseWrap<Boolean> delAppLog(@Validated @RequestBody DelAppUpdateDTO dto) {
        return remoteAppApi.delAppLog(dto);
    }

    @PostMapping("/page")
    @ApiOperation("分页获取app更新记录")
    ResponseWrap<PageVo<AppLogVO>> page(@Validated @RequestBody PageAppUpdateDTO dto) {
        return remoteAppApi.page(dto);
    }
}
