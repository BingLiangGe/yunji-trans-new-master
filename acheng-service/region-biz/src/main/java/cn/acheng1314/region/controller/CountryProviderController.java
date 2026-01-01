package cn.acheng1314.region.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.region.dto.AddCountryProviderDTO;
import cn.acheng1314.region.dto.CountryProviderPageDTO;
import cn.acheng1314.region.dto.DelCountryProviderDTO;
import cn.acheng1314.region.dto.EditCountryProviderDTO;
import cn.acheng1314.region.entity.CountryProvider;
import cn.acheng1314.region.service.ICountryProviderService;
import cn.acheng1314.region.vo.CountryProviderPageVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author fangjiawen
 * @date 2020/4/13 10:47
 * @Description:
 */
@RestController
@RequestMapping("/countryProvider")
@Api("国家服务商配置控制器")
public class CountryProviderController {

    @Autowired
    private ICountryProviderService countryProviderService;

    @PostMapping("/page")
    @ApiOperation(value = "分页查询所有国家服务商信息")
    public ResponseWrap<PageVo<CountryProviderPageVO>> page(@Validated @RequestBody CountryProviderPageDTO dto) {
        return countryProviderService.findPage(dto);
    }

    @PostMapping("/add")
    @ApiOperation(value = "添加国家服务商配置")
    public ResponseWrap<CountryProvider> add(@Validated @RequestBody AddCountryProviderDTO dto) {
        return countryProviderService.add(dto);
    }

    @PostMapping("/update")
    @ApiOperation(value = "修改国家服务商配置")
    public ResponseWrap<CountryProvider> edit(@Validated @RequestBody EditCountryProviderDTO dto) {
        return countryProviderService.update(dto);
    }

    @PostMapping("/del")
    @ApiOperation(value = "删除国家服务商配置")
    public ResponseWrap<Boolean> delete(@Validated @RequestBody DelCountryProviderDTO dto) {
        if (CollectionUtils.isEmpty(dto.getCountryProviderIds())) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "删除配置信息失败，未选中配置信息！");
        }
        return countryProviderService.deleteByIds(dto.getCountryProviderIds());
    }


}
