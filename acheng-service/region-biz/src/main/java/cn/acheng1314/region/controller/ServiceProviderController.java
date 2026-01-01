package cn.acheng1314.region.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.region.dto.*;
import cn.acheng1314.region.entity.ServiceProvider;
import cn.acheng1314.region.service.IServiceProviderService;
import cn.acheng1314.region.vo.ProviderVO;
import cn.acheng1314.region.vo.ServiceProviderVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author yunji01
 */
@RestController
@RequestMapping("/serviceProvider")
@Api("服务商控制器")
public class ServiceProviderController {

    @Autowired
    private IServiceProviderService serviceProviderService;


    @ApiOperation(value = "创建服务商")
    @PostMapping("/add")
    public ResponseWrap<Boolean> addProvider(@Validated @RequestBody ServiceProviderDTO dto) {
        if (null != dto.getId()) {
            return ResponseWrap.<Boolean>instance()
                    .initHttpCode(HttpStatus.BAD_REQUEST, "创建服务商失败，创建时服务商id不应存在！");
        }
        return serviceProviderService.addServiceProvider(dto);
    }

    @ApiOperation(value = "根据服务商id获取服务商")
    @PostMapping("/getServiceProvider")
    public ResponseWrap<ServiceProvider> getProvider(@Validated @RequestBody GetServiceProviderDTO dto) {
        return serviceProviderService.getProviderById(dto);
    }

    @ApiOperation(value = "根据服务商ID列表删除对应服务商")
    @PostMapping("/del")
    public ResponseWrap<Boolean> delProvider(@Validated @RequestBody DelServiceProviderDTO dto) {
        if (CollectionUtils.isEmpty(dto.getServiceProviderIds())) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "删除服务商信息失败，未选中服务商信息！");
        }
        return serviceProviderService.delByIds(dto.getServiceProviderIds());
    }


    @ApiOperation(value = "更新服务商信息")
    @PostMapping("/update")
    public ResponseWrap<Boolean> updateProvider(@Validated @RequestBody ServiceProviderDTO dto) {
        if (null == dto.getId()) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "修改服务商失败，修改服务商时id应存在！");
        }
        return serviceProviderService.updateServiceProvider(dto);
    }


    @ApiOperation("查询服务商的分页信息")
    @PostMapping("/page")
    public ResponseWrap<PageVo<ServiceProvider>> page(@Validated @RequestBody ServiceProviderPageDTO dto) {
        return serviceProviderService.findPage(dto);
    }

    @ApiOperation("查询所有服务商的信息")
    @GetMapping("/getAllList")
    public ResponseWrap<List<ServiceProvider>> list() {
        return ResponseWrap.<List<ServiceProvider>>instance().wrap(serviceProviderService.list(), "查询所有服务商的信息成功！");
    }

    @PostMapping("/getProviderByRegionId")
    @ApiOperation(value = "根据服务商id获取服务商")
    public ResponseWrap<ServiceProviderVO> getProviderByRegionId(@Validated @RequestBody GetRegionDTO dto) {
        return serviceProviderService.getProviderByRegionId(dto);
    }

    @PostMapping("/getProviderByRegionIdAndCode")
    @ApiOperation(value = "根据服务商id和国家code获取服务商")
    public ResponseWrap<ProviderVO> getProviderByRegionIdAndCode(@Validated @RequestBody GetProviderDTO dto) {
        return serviceProviderService.getProviderByRegionIdAndCode(dto);
    }

}
