package cn.acheng1314.region.service.impl;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.region.dto.CountryCodePageDTO;
import cn.acheng1314.region.entity.CountryCodeConfig;
import cn.acheng1314.region.mapper.CountryCodeConfigMapper;
import cn.acheng1314.region.service.ICountryCodeConfigService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author fangjiawen
 * @date 2020/4/13 09:30
 * @Description:
 */
@Service("countryCodeConfigService")
@Slf4j
public class CountryCodeConfigServiceImpl extends ServiceImpl<CountryCodeConfigMapper, CountryCodeConfig> implements ICountryCodeConfigService {


    /**
     * 根据简称查询配置信息
     *
     * @param shortName
     * @return
     */
    @Override
    public CountryCodeConfig getCodeConfigByShortName(String shortName) {
        return getOne(Wrappers.<CountryCodeConfig>lambdaQuery().eq(CountryCodeConfig::getShortName, shortName));
    }

    /**
     * 分页查询配置信息
     * @param dto
     * @return
     */
    @Override
    public ResponseWrap<PageVo<CountryCodeConfig>> findPage(CountryCodePageDTO dto) {
        IPage<CountryCodeConfig> page = page(new Page<>(dto.getPageNum(), dto.getPageSize()),
                Wrappers.<CountryCodeConfig>lambdaQuery()
                        .like(StringUtils.isNotBlank(dto.getChineseName()), CountryCodeConfig::getChineseName, dto.getChineseName())
                        .orderByDesc(CountryCodeConfig::getId)
        );
        return ResponseWrap.<CountryCodeConfig>instance().coverToPage(page, "获取国家配置分页数据成功！");
    }


    @Override
    public List<CountryCodeConfig> findList(List<Long> countryListIds) {
        List<CountryCodeConfig> result = new ArrayList<>();
        if (countryListIds.size() > 1) {
            //批量查询
            result = list(Wrappers.<CountryCodeConfig>lambdaQuery().in(CountryCodeConfig::getId, countryListIds).orderByDesc(CountryCodeConfig::getId));
        } else {
            //单个查询
            CountryCodeConfig region = getById(countryListIds.get(0));
            result.add(region);
        }
        return result;
    }
}
