package cn.acheng1314.admin.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.region.dto.CountryCodePageDTO;
import cn.acheng1314.region.entity.CountryCodeConfig;
import cn.acheng1314.region.feign.RemoteCountryCodeConfigApi;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author fangjiawen
 * @date 2020/4/13 16:47
 * @Description:
 */
@AllArgsConstructor
@RestController
@RequestMapping("/countryCode")
@Api("国家代码配置控制器")
public class CountryCodeConfigController {

    private final RemoteCountryCodeConfigApi remoteCountryCodeConfigApi;

    /**
     * 根据国家简码获取配置信息
     *
     * @param shortName
     * @return
     */
    @GetMapping("/{shortName}")
    @ApiOperation(value = "根据国家简码获取配置信息")
    public ResponseWrap<CountryCodeConfig> getRegion(@PathVariable("shortName") String shortName) {
        return remoteCountryCodeConfigApi.getRegion(shortName);
    }

    /**
     * 分页查询配置信息
     *
     * @param dto
     * @return
     */
    @PostMapping("/page")
    @ApiOperation(value = "分页查询配置信息")
    public ResponseWrap<PageVo<CountryCodeConfig>> page(@Validated @RequestBody CountryCodePageDTO dto) {
        return remoteCountryCodeConfigApi.page(dto);
    }

    @GetMapping("/getAllList")
    @ApiOperation(value = "查询所有配置信息")
    public ResponseWrap<List<CountryCodeConfig>> list() {
        return remoteCountryCodeConfigApi.getAllList();
    }


}
