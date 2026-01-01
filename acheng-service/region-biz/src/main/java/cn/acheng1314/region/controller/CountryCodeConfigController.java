package cn.acheng1314.region.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.region.dto.CountryCodePageDTO;
import cn.acheng1314.region.entity.CountryCodeConfig;
import cn.acheng1314.region.service.ICountryCodeConfigService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author fangjiawen
 * @date 2020/4/13 10:34
 * @Description:
 */
@RestController
@RequestMapping("/countryCode")
@Api("国家代码配置控制器")
public class CountryCodeConfigController {

    @Autowired
    private ICountryCodeConfigService countryCodeConfigService;

    @GetMapping("/{shortName}")
    @ApiOperation(value = "根据国家简码获取配置信息")
    public ResponseWrap<CountryCodeConfig> getRegion(@PathVariable("shortName") String shortName) {
        return ResponseWrap.<CountryCodeConfig>instance().wrap(countryCodeConfigService.getCodeConfigByShortName(shortName), "获取配置信息成功");
    }

    @PostMapping("/page")
    @ApiOperation(value = "分页查询配置信息")
    public ResponseWrap<PageVo<CountryCodeConfig>> page(@Validated @RequestBody CountryCodePageDTO dto) {
        return countryCodeConfigService.findPage(dto);
    }

    @GetMapping("/getAllList")
    @ApiOperation(value = "查询所有配置信息")
    public ResponseWrap<List<CountryCodeConfig>> getAllList() {
        return ResponseWrap.<List<CountryCodeConfig>>instance().wrap(countryCodeConfigService.list(),"查询所有配置信息成功");
    }

}
