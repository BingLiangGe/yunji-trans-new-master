package cn.acheng1314.admin.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.region.dto.DelServiceProviderDTO;
import cn.acheng1314.region.dto.GetServiceProviderDTO;
import cn.acheng1314.region.dto.ServiceProviderDTO;
import cn.acheng1314.region.dto.ServiceProviderPageDTO;
import cn.acheng1314.region.entity.ServiceProvider;
import cn.acheng1314.region.feign.RemoteProviderApi;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * @author yunji01
 */
@RestController
@RequestMapping("/serviceProvider")
@Api("服务商控制器")
@AllArgsConstructor
public class ProviderController {

    private final RemoteProviderApi remoteProviderApi;


    @ApiOperation(value = "创建服务商")
    @PostMapping("/add")
    public ResponseWrap<Boolean> addRegion(@Validated @RequestBody ServiceProviderDTO dto) {
        return remoteProviderApi.add(dto);
    }

    @PostMapping("/getServiceProvider")
    @ApiOperation(value = "根据服务商id获取服务商")
    public ResponseWrap<ServiceProvider> getProvider(@Validated @RequestBody GetServiceProviderDTO dto) {
        return remoteProviderApi.getById(dto);
    }


    @ApiOperation(value = "根据服务商ID列表删除对应服务商")
    @PostMapping("/del")
    public ResponseWrap<Boolean> delProvider(@Validated @RequestBody DelServiceProviderDTO dto) {
        return remoteProviderApi.del(dto);
    }

    @ApiOperation(value = "更新服务商信息")
    @PostMapping("/update")
    public ResponseWrap<Boolean> updateProvider(@Validated @RequestBody ServiceProviderDTO dto) {
        return remoteProviderApi.update(dto);
    }

    @ApiOperation("查询服务商的分页信息")
    @PostMapping("/page")
    public ResponseWrap<PageVo<ServiceProvider>> page(@Validated @RequestBody ServiceProviderPageDTO dto) {
        return remoteProviderApi.page(dto);
    }

    @ApiOperation("查询所有服务商的信息")
    @GetMapping("/getAllList")
    public ResponseWrap<List<ServiceProvider>> list(){
        return remoteProviderApi.getAllList();
    }

}
