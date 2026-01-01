package cn.acheng1314.multimedia.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.multimedia.dto.DeviceResourceDTO;
import cn.acheng1314.multimedia.model.DeviceResource;
import cn.acheng1314.multimedia.service.IDeviceResourceService;
import cn.acheng1314.multimedia.tag.Add;
import cn.acheng1314.multimedia.tag.Delete;
import cn.acheng1314.multimedia.tag.Query;
import cn.acheng1314.multimedia.tag.Update;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Objects;

@Api(description = "设备资源处理接口")
@RestController
@RequestMapping("/device/resource")
public class DeviceResourceController {

    @Autowired
    private IDeviceResourceService deviceResourceService;

    @PostMapping("page")
    @ApiOperation(value = "分页获取设备资源列表")
    public ResponseWrap<PageVo<DeviceResource>> page(@Validated(Query.class) @RequestBody DeviceResourceDTO dto) {
        return deviceResourceService.pageList(dto);
    }

    @PostMapping("add")
    @ApiOperation(value = "添加设备资源")
    public ResponseWrap<Void> add(@Validated(Add.class) @RequestBody DeviceResourceDTO dto) {
        return deviceResourceService.add(dto);
    }

    @PostMapping("update")
    @ApiOperation(value = "修改设备资源")
    public ResponseWrap<Void> update(@Validated(Update.class) @RequestBody DeviceResourceDTO dto) {
        return deviceResourceService.edit(dto);
    }

    @PostMapping("del")
    @ApiOperation(value = "删除设备资源")
    public ResponseWrap<Void> del(@Validated(Delete.class) @RequestBody DeviceResourceDTO dto) {
        return deviceResourceService.del(dto);
    }

    @PostMapping("list")
    public ResponseWrap<List<DeviceResource>> list(@RequestBody DeviceResourceDTO dto){
        List<DeviceResource> list = deviceResourceService.list(Wrappers.<DeviceResource>lambdaQuery()
                .eq(StringUtils.isNotEmpty(dto.getRegionId()), DeviceResource::getRegionId, dto.getRegionId())
                .eq(!Objects.equals(dto.getType(), null), DeviceResource::getType, dto.getType()));
        return ResponseWrap.<DeviceResource>instance().list(list);
    }
}
