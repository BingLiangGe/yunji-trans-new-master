package cn.acheng1314.region.service;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.region.dto.CountryCodePageDTO;
import cn.acheng1314.region.entity.CountryCodeConfig;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @author fangjiawen
 * @date 2020/4/13 09:29
 * @Description:
 */
public interface ICountryCodeConfigService extends IService<CountryCodeConfig> {

    CountryCodeConfig getCodeConfigByShortName(String shortName);

    /**
     * 分页查询配置信息
     * @param dto
     * @return
     */
    ResponseWrap<PageVo<CountryCodeConfig>> findPage(CountryCodePageDTO dto);

    List<CountryCodeConfig> findList(List<Long> countryListIds);
}
