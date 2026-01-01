package cn.acheng1314.admin.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.AddAppTypeDTO;
import cn.acheng1314.device.dto.DelAppTypeDTO;
import cn.acheng1314.device.dto.PageAppTypeDTO;
import cn.acheng1314.device.dto.UpdateAppTypeDTO;
import cn.acheng1314.device.feign.RemoteAppTypeApi;
import cn.acheng1314.device.vo.AppTypeVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author cheng
 */
@Api("app类型管理控制器")
@RestController
@RequestMapping("/appType")
@AllArgsConstructor
public class AppTypeController {

    public final RemoteAppTypeApi remoteAppTypeApi;

    @PostMapping("/add")
    @ApiOperation("添加app类型")
    public ResponseWrap<Boolean> add(@Validated @RequestBody AddAppTypeDTO dto) {
        return remoteAppTypeApi.add(dto);
    }

    @PostMapping("/update")
    @ApiOperation("修改app类型")
    public ResponseWrap<Boolean> update(@Validated @RequestBody UpdateAppTypeDTO dto) {
        return remoteAppTypeApi.update(dto);
    }

    @PostMapping("/page")
    @ApiOperation("获取app类型分页数据")
    public ResponseWrap<PageVo<AppTypeVO>> page(@Validated @RequestBody PageAppTypeDTO dto) {
        return remoteAppTypeApi.page(dto);
    }

    @PostMapping("/del")
    @ApiOperation("删除app类型")
    public ResponseWrap<Boolean> del(@Validated @RequestBody DelAppTypeDTO dto) {
        return remoteAppTypeApi.del(dto);
    }
}
