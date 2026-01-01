package cn.acheng1314.region.service;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.region.dto.AddCountryProviderDTO;
import cn.acheng1314.region.dto.CountryProviderPageDTO;
import cn.acheng1314.region.dto.EditCountryProviderDTO;
import cn.acheng1314.region.entity.CountryProvider;
import cn.acheng1314.region.entity.ServiceProvider;
import cn.acheng1314.region.vo.CountryProviderPageVO;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface ICountryProviderService extends IService<CountryProvider> {

    ServiceProvider getProviderIdByCountryShortName(String shortName);

    ResponseWrap<PageVo<CountryProviderPageVO>> findPage(CountryProviderPageDTO dto);

    ResponseWrap<CountryProvider> add(AddCountryProviderDTO dto);

    ResponseWrap<CountryProvider> update(EditCountryProviderDTO dto);

    ResponseWrap<Boolean> deleteByIds(List<Long> countryProviderIds);
}
