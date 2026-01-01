package cn.acheng1314.admin.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.region.dto.*;
import cn.acheng1314.region.entity.Region;
import cn.acheng1314.region.feign.RemoteRegionApi;
import cn.acheng1314.region.vo.RegionPageVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/region")
@Api(description = "渠道信息控制器")
@AllArgsConstructor
public class RegionController {

    private final RemoteRegionApi remoteRegionApi;

    @PostMapping("/getRegion")
    @ApiOperation(value = "根据渠道id获取渠道")
    public ResponseWrap<Region> getRegion(@Validated @RequestBody GetRegionDTO dto) {
        return remoteRegionApi.getRegion(dto);
    }

    @ApiOperation(value = "根据渠道ID列表删除对应渠道")
    @PostMapping("/del")
    public ResponseWrap<Boolean> delRegion(@Validated @RequestBody DelRegionDTO dto) {
        return remoteRegionApi.delRegion(dto);
    }

    @ApiOperation(value = "创建渠道信息")
    @PostMapping("/add")
    public ResponseWrap<Boolean> addRegion(@Validated @RequestBody RegionDTO dto) {
        return remoteRegionApi.addRegion(dto);
    }

    @ApiOperation(value = "更新渠道信息")
    @PostMapping("/update")
    public ResponseWrap<Boolean> updateRegion(@Validated @RequestBody RegionUpdateDTO dto) {
        return remoteRegionApi.updateRegion(dto);
    }

    @ApiOperation("查询渠道的分页信息")
    @PostMapping("/page")
    public ResponseWrap<PageVo<RegionPageVO>> page(@Validated @RequestBody RegionPageDTO dto) {
        return remoteRegionApi.page(dto);
    }

    @ApiOperation(value = "根据渠道id获取渠道列表，不分页")
    @PostMapping("/list")
    public ResponseWrap<List<Region>> list(@Validated @RequestBody RegionListDTO dto) {
        return remoteRegionApi.list(dto);
    }

    @ApiOperation(value = "获取所有渠道列表，不分页")
    @GetMapping("/getAllList")
    public ResponseWrap<List<Region>> allList() {
        return remoteRegionApi.getAllList();
    }

}
