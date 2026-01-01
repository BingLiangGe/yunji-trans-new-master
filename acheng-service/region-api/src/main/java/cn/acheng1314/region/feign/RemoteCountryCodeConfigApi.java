package cn.acheng1314.region.feign;

/**
 * @author fangjiawen
 * @date 2020/4/13 16:49
 * @Description:
 */

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.region.dto.CountryCodePageDTO;
import cn.acheng1314.region.entity.CountryCodeConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 渠道服务
 */
@FeignClient(contextId = "remoteCountryConfigApi", value = "acheng-region")
public interface RemoteCountryCodeConfigApi {

    /**
     * 根据国家简码获取配置信息
     * @param shortName
     * @return
     */
    @GetMapping("/countryCode/{shortName}")
    @ResponseBody
    ResponseWrap<CountryCodeConfig> getRegion(@PathVariable("shortName") String shortName);

    /**
     * 分页查询配置信息
     * @param dto
     * @return
     */
    @PostMapping("/countryCode/page")
    @ResponseBody
    ResponseWrap<PageVo<CountryCodeConfig>> page(@Validated @RequestBody CountryCodePageDTO dto);

    /**
     * 查询所有配置信息
     * @return
     */
    @GetMapping("/countryCode/getAllList")
    @ResponseBody
    ResponseWrap<List<CountryCodeConfig>> getAllList();

}
