package cn.acheng1314.region.service.impl;

import acheng1314.cn.exceptions.NotFoundException;
import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.region.dto.AddCountryProviderDTO;
import cn.acheng1314.region.dto.CountryProviderPageDTO;
import cn.acheng1314.region.dto.EditCountryProviderDTO;
import cn.acheng1314.region.dto.GetServiceProviderDTO;
import cn.acheng1314.region.entity.CountryCodeConfig;
import cn.acheng1314.region.entity.CountryProvider;
import cn.acheng1314.region.entity.ServiceProvider;
import cn.acheng1314.region.mapper.CountryProviderMapper;
import cn.acheng1314.region.service.ICountryCodeConfigService;
import cn.acheng1314.region.service.ICountryProviderService;
import cn.acheng1314.region.service.IServiceProviderService;
import cn.acheng1314.region.vo.CountryProviderPageVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author fangjiawen
 * @date 2020/4/13 09:35
 * @Description:
 */
@Service("countryProviderServiceImpl")
@Slf4j
public class CountryProviderServiceImpl extends ServiceImpl<CountryProviderMapper, CountryProvider> implements ICountryProviderService {

    @Autowired
    private IServiceProviderService serviceProviderService;

    @Autowired
    private ICountryCodeConfigService countryCodeConfigService;

    @Autowired
    private CountryProviderMapper countryProviderMapper;

    /**
     * 根据国家简称查询服务商
     *
     * @param shortName
     * @return
     */
    @Override
    public ServiceProvider getProviderIdByCountryShortName(String shortName) {
        CountryProvider provider = getOne(Wrappers.<CountryProvider>lambdaQuery().eq(CountryProvider::getCountryShortName, shortName));
        if (null != provider) {
            ResponseWrap<ServiceProvider> responseWrap = serviceProviderService.getProviderById(new GetServiceProviderDTO(provider.getProviderId()));
            return responseWrap.getData();
        }
        return null;
    }

    /**
     * 分页查询所有国家服务商信息
     *
     * @param dto
     * @return
     */
    @Override
    public ResponseWrap<PageVo<CountryProviderPageVO>> findPage(CountryProviderPageDTO dto) {
        IPage<CountryProvider> providerIPage = page(new Page<>(dto.getPageNum(), dto.getPageSize()),
                Wrappers.<CountryProvider>lambdaQuery()
                        .eq(StringUtils.isNotBlank(dto.getShortName()), CountryProvider::getCountryShortName, dto.getShortName())
                        .orderByDesc(CountryProvider::getId)
        );
        IPage<CountryProviderPageVO> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        List<CountryProvider> countryProviders = providerIPage.getRecords();

        if (CollectionUtils.isEmpty(countryProviders)) {
            return ResponseWrap.<CountryProviderPageVO>instance().coverToPage(page, "查询设备列表成功！");
        }

        Map<Long, CountryCodeConfig> countryTypeMap = new HashMap<>();
        List<Long> countryListIds = countryProviders.stream().map(CountryProvider::getCountryId).distinct().collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(countryListIds)) {
            List<CountryCodeConfig> configList = countryCodeConfigService.findList(countryListIds);
            if (CollectionUtils.isNotEmpty(configList)) {
                configList.forEach(countryTypeObj -> countryTypeMap.put(countryTypeObj.getId(), countryTypeObj));
            }
        }

        Map<Integer, ServiceProvider> providerTypeMap = new HashMap<>();
        List<Integer> providerListIds = countryProviders.stream().map(CountryProvider::getProviderId).distinct().collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(providerListIds)) {
            List<ServiceProvider> providerList = serviceProviderService.findList(providerListIds);
            if (CollectionUtils.isNotEmpty(providerList)) {
                providerList.forEach(providerTypeObj -> providerTypeMap.put(providerTypeObj.getId(), providerTypeObj));
            }
        }

        List<CountryProviderPageVO> resultList = countryProviders.stream().map(countryProvider -> {
            CountryProviderPageVO pageVO = new CountryProviderPageVO();
            pageVO.setId(countryProvider.getId());
            pageVO.setCountryId(countryProvider.getCountryId());
            pageVO.setProviderId(countryProvider.getProviderId());

            CountryCodeConfig countryCodeConfig = countryTypeMap.get(countryProvider.getCountryId());
            if (null != countryCodeConfig) {
                pageVO.setCountryChineseName(countryCodeConfig.getChineseName());
                pageVO.setCountryShortName(countryCodeConfig.getShortName());
            }
            ServiceProvider serviceProvider = providerTypeMap.get(countryProvider.getProviderId());
            if (null != serviceProvider) {
                pageVO.setProviderName(serviceProvider.getName());
                pageVO.setProviderOss(serviceProvider.getOss());
                pageVO.setProviderUrl(serviceProvider.getUrl());
                pageVO.setProviderWs(serviceProvider.getWs());
                pageVO.setProviderRemark(serviceProvider.getRemark());
            }
            return pageVO;
        }).collect(Collectors.toList());

        page.setRecords(resultList);
        page.setTotal(providerIPage.getTotal());

        return ResponseWrap.<CountryProviderPageVO>instance().coverToPage(page, "分页查询国家服务商列表成功！");
    }

    /**
     * 添加国家服务商
     *
     * @param dto
     * @return
     */
    @SneakyThrows
    @Override
    public ResponseWrap<CountryProvider> add(AddCountryProviderDTO dto) {
        CountryProvider provider = getOne(Wrappers.<CountryProvider>lambdaQuery().eq(CountryProvider::getCountryId, dto.getCountryId()));
        if (null != provider) {
            return ResponseWrap.<CountryProvider>instance().initHttpCode(HttpStatus.BAD_REQUEST, "该国家已经存在服务商，不能添加多个");
        }
        ResponseWrap<ServiceProvider> providerResponseWrap = serviceProviderService.getProviderById(new GetServiceProviderDTO(dto.getProviderId()));
        ServiceProvider serviceProvider = providerResponseWrap.getData();
        if (null == serviceProvider) {
            throw new NotFoundException("未找到该服务商！");
        }
        CountryCodeConfig codeConfig = countryCodeConfigService.getById(dto.getCountryId());
        if (null == codeConfig) {
            throw new NotFoundException("未找到该国家！");
        }

        CountryProvider countryProvider = new CountryProvider();
        countryProvider.setCountryId(dto.getCountryId());
        countryProvider.setProviderId(dto.getProviderId());
        countryProvider.setCountryShortName(codeConfig.getShortName());
        countryProviderMapper.insert(countryProvider);
        return ResponseWrap.<CountryProvider>instance().wrap(countryProvider, "添加成功！");
    }

    @SneakyThrows
    @Override
    public ResponseWrap<CountryProvider> update(EditCountryProviderDTO dto) {
        CountryProvider provider = getById(dto.getId());
        if (null == provider) {
            return ResponseWrap.<CountryProvider>instance().initHttpCode(HttpStatus.BAD_REQUEST, "该配置不存在");
        }
        //如果国家没变
        if(dto.getCountryId().longValue() == provider.getCountryId().longValue()) {
            provider.setProviderId(dto.getProviderId());
            provider.setCountryId(dto.getCountryId());
            countryProviderMapper.updateById(provider);
            return ResponseWrap.<CountryProvider>instance().wrap(provider, "修改成功！");
        }

        CountryProvider oldProvider = getOne(Wrappers.<CountryProvider>lambdaQuery().eq(CountryProvider::getCountryId, dto.getCountryId()));
        if (null != oldProvider) {
            return ResponseWrap.<CountryProvider>instance().initHttpCode(HttpStatus.BAD_REQUEST, "该国家已经存在服务商，不能添加多个");
        }
        ResponseWrap<ServiceProvider> providerResponseWrap = serviceProviderService.getProviderById(new GetServiceProviderDTO(dto.getProviderId()));
        ServiceProvider serviceProvider = providerResponseWrap.getData();
        if (null == serviceProvider) {
            throw new NotFoundException("未找到该服务商！");
        }
        CountryCodeConfig codeConfig = countryCodeConfigService.getById(dto.getCountryId());
        if (null == codeConfig) {
            throw new NotFoundException("未找到该国家！");
        }
        provider.setProviderId(dto.getProviderId());
        provider.setCountryId(dto.getCountryId());
        provider.setCountryShortName(codeConfig.getShortName());
        countryProviderMapper.updateById(provider);
        return ResponseWrap.<CountryProvider>instance().wrap(provider, "修改成功！");
    }

    @SneakyThrows
    @Override
    public ResponseWrap<Boolean> deleteByIds(List<Long> countryProviderIds) {
        Boolean removeResult = null;
        try {
            if (countryProviderIds.size() > 1) {
                //批量删除
                removeResult = this.removeByIds(countryProviderIds);
            } else {
                //单个删除
                removeResult = this.removeById(countryProviderIds.get(0));
            }
            if (!removeResult) {
                throw new Exception("删除配置错误！");
            }
        } catch (Exception e) {
            log.info("渠道服务 -> 删除配置错误!", e);
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "配置删除失败！");
        }
        return ResponseWrap.<Boolean>instance().wrap(removeResult, "删除配置成功！");
    }

}
