package cn.acheng1314.admin.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.region.dto.AddCountryProviderDTO;
import cn.acheng1314.region.dto.CountryProviderPageDTO;
import cn.acheng1314.region.dto.DelCountryProviderDTO;
import cn.acheng1314.region.dto.EditCountryProviderDTO;
import cn.acheng1314.region.feign.RemoteCountryProviderApi;
import cn.acheng1314.region.vo.CountryProviderPageVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author fangjiawen
 * @date 2020/4/13 16:57
 * @Description:
 */
@AllArgsConstructor
@RestController
@RequestMapping("/countryProvider")
@Api("国家服务商配置控制器")
public class CountryProviderController {

    private final RemoteCountryProviderApi remoteCountryProviderApi;

    /**
     * 分页查询所有国家服务商信息
     *
     * @param dto
     * @return
     */
    @PostMapping("/page")
    @ApiOperation(value = "分页查询所有国家服务商信息")
    public ResponseWrap<PageVo<CountryProviderPageVO>> page(@Validated @RequestBody CountryProviderPageDTO dto) {
        return remoteCountryProviderApi.page(dto);
    }

    /**
     * 添加国家服务商配置
     *
     * @param dto
     * @return
     */
    @PostMapping("/add")
    @ApiOperation(value = "添加国家服务商配置")
    public ResponseWrap add(@Validated @RequestBody AddCountryProviderDTO dto) {
        return remoteCountryProviderApi.add(dto);
    }

    /**
     * 修改国家服务商配置
     *
     * @param dto
     * @return
     */
    @PostMapping("/update")
    @ApiOperation(value = "修改国家服务商配置")
    public ResponseWrap edit(@Validated @RequestBody EditCountryProviderDTO dto) {
        return remoteCountryProviderApi.edit(dto);
    }

    /**
     * 删除国家服务商配置
     *
     * @param dto
     * @return
     */
    @PostMapping("/del")
    @ApiOperation(value = "删除国家服务商配置")
    public ResponseWrap delete(@Validated @RequestBody DelCountryProviderDTO dto) {
        return remoteCountryProviderApi.delete(dto);
    }
}
