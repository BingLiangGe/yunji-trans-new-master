package cn.acheng1314.region.feign;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.region.dto.*;
import cn.acheng1314.region.entity.ServiceProvider;
import cn.acheng1314.region.vo.ProviderVO;
import cn.acheng1314.region.vo.ServiceProviderVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 渠道服务
 */
@FeignClient(contextId = "remoteProviderApi", value = "acheng-region")
public interface RemoteProviderApi {

    /**
     * 创建服务商
     *
     * @param dto
     * @return
     */
    @PostMapping("/serviceProvider/add")
    @ResponseBody
    ResponseWrap<Boolean> add(@Validated @RequestBody ServiceProviderDTO dto);

    /**
     * 根据服务商id获取服务商
     *
     * @param dto
     * @return
     */
    @PostMapping("/serviceProvider/getServiceProvider")
    @ResponseBody
    ResponseWrap<ServiceProvider> getById(@Validated @RequestBody GetServiceProviderDTO dto);

    /**
     * 根据服务商ID列表删除对应服务商
     *
     * @param dto
     * @return
     */
    @PostMapping("/serviceProvider/del")
    @ResponseBody
    ResponseWrap<Boolean> del(@Validated @RequestBody DelServiceProviderDTO dto);

    /**
     * 更新服务商信息
     *
     * @param dto
     * @return
     */
    @PostMapping("/serviceProvider/update")
    @ResponseBody
    ResponseWrap<Boolean> update(@Validated @RequestBody ServiceProviderDTO dto);

    /**
     * 查询服务商的分页信息
     *
     * @param dto
     * @return
     */
    @PostMapping("/serviceProvider/page")
    ResponseWrap<PageVo<ServiceProvider>> page(@Validated @RequestBody ServiceProviderPageDTO dto);

    @PostMapping("/serviceProvider/getProviderByRegionId")
    ResponseWrap<ServiceProviderVO> getProviderByRegionId(@Validated @RequestBody GetRegionDTO dto);


    @PostMapping("/serviceProvider/getProviderByRegionIdAndCode")
    ResponseWrap<ProviderVO> getProviderByRegionIdAndCode(@Validated @RequestBody GetProviderDTO dto);

    @ApiOperation("查询所有服务商的信息")
    @GetMapping("/serviceProvider/getAllList")
    ResponseWrap<List<ServiceProvider>> getAllList();
}
