package cn.acheng1314.region.feign;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.region.dto.AddCountryProviderDTO;
import cn.acheng1314.region.dto.CountryProviderPageDTO;
import cn.acheng1314.region.dto.DelCountryProviderDTO;
import cn.acheng1314.region.dto.EditCountryProviderDTO;
import cn.acheng1314.region.vo.CountryProviderPageVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * 渠道服务
 */
@FeignClient(contextId = "remoteCountryProviderApi", value = "acheng-region")
public interface RemoteCountryProviderApi {

    /**
     * 分页查询所有国家服务商信息
     * @param dto
     * @return
     */
    @PostMapping("/countryProvider/page")
    @ResponseBody
    ResponseWrap<PageVo<CountryProviderPageVO>> page(@Validated @RequestBody CountryProviderPageDTO dto);

    /**
     * 添加国家服务商配置
     * @param dto
     * @return
     */
    @PostMapping("/countryProvider/add")
    @ApiOperation(value = "添加国家服务商配置")
    @ResponseBody
    ResponseWrap add(@Validated @RequestBody AddCountryProviderDTO dto);

    /**
     * 修改国家服务商配置
     * @param dto
     * @return
     */
    @PostMapping("/countryProvider/update")
    @ResponseBody
    ResponseWrap edit(@Validated @RequestBody EditCountryProviderDTO dto);

    /**
     * 删除国家服务商配置
     * @param dto
     * @return
     */
    @PostMapping("/countryProvider/del")
    @ResponseBody
    ResponseWrap delete(@Validated @RequestBody DelCountryProviderDTO dto);

}
