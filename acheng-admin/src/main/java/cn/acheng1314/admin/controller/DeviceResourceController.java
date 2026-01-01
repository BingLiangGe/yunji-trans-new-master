package cn.acheng1314.admin.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.multimedia.dto.DeviceResourceDTO;
import cn.acheng1314.multimedia.feign.RemoteDeviceResourceApi;
import cn.acheng1314.multimedia.model.DeviceResource;
import cn.acheng1314.multimedia.tag.Add;
import cn.acheng1314.multimedia.tag.Delete;
import cn.acheng1314.multimedia.tag.Update;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import cn.acheng1314.multimedia.tag.Query;

@Api(description = "设备资源")
@RestController
@RequestMapping("/device/resource")
public class DeviceResourceController {

    @Autowired
    private RemoteDeviceResourceApi remoteResourceVideoApi;

    @PostMapping("page")
    @ApiOperation(value = "渠道资源列表")
    public ResponseWrap<PageVo<DeviceResource>> page(@Validated(Query.class) @RequestBody DeviceResourceDTO dto){
        return remoteResourceVideoApi.page(dto);
    }

    @PostMapping("add")
    @ApiOperation(value = "添加渠道资源")
    public ResponseWrap<Void> add(@Validated(Add.class) @RequestBody DeviceResourceDTO dto){
        return remoteResourceVideoApi.add(dto);
    }

    @PostMapping("update")
    @ApiOperation(value = "修改渠道资源")
    public ResponseWrap<Void> update(@Validated(Update.class) @RequestBody DeviceResourceDTO dto){
        return remoteResourceVideoApi.update(dto);
    }

    @PostMapping("del")
    @ApiOperation(value = "删除渠道资源")
    public ResponseWrap<Void> del(@Validated(Delete.class) @RequestBody DeviceResourceDTO dto){
        return remoteResourceVideoApi.del(dto);
    }

}
