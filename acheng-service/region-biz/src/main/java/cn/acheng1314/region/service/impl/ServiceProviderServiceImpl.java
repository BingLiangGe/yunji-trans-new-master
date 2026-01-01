package cn.acheng1314.region.service.impl;

import acheng1314.cn.exceptions.NotFoundException;
import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.region.dto.*;
import cn.acheng1314.region.entity.Region;
import cn.acheng1314.region.entity.ServiceProvider;
import cn.acheng1314.region.mapper.ServiceProviderMapper;
import cn.acheng1314.region.service.ICountryProviderService;
import cn.acheng1314.region.service.IRegionService;
import cn.acheng1314.region.service.IServiceProviderService;
import cn.acheng1314.region.vo.ProviderVO;
import cn.acheng1314.region.vo.ServiceProviderVO;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service("serviceProviderService")
@Slf4j
public class ServiceProviderServiceImpl extends ServiceImpl<ServiceProviderMapper, ServiceProvider> implements IServiceProviderService {

    @Autowired
    private IRegionService regionService;

    @Autowired
    private ICountryProviderService countryProviderService;

    @Override
    public ResponseWrap<Boolean> addServiceProvider(ServiceProviderDTO dto) {
        ServiceProvider serviceProvider = JSONObject.parseObject(JSONObject.toJSONString(dto), ServiceProvider.class);
        Boolean saveFlag = null;
        try {
            saveFlag = save(serviceProvider);
            if (!saveFlag) {
                throw new Exception("添加服务商失败！");
            }
        } catch (Exception e) {
            log.error("渠道服务 -> 增加服务商失败！", e);
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "服务商创建失败！或有相同服务商！");
        }
        return ResponseWrap.<Boolean>instance().wrap(saveFlag, "创建服务商成功！");
    }

    @Override
    public ResponseWrap<Boolean> updateServiceProvider(ServiceProviderDTO dto) {
        ServiceProvider serviceProvider = JSONObject.parseObject(JSONObject.toJSONString(dto), ServiceProvider.class);
        Boolean updateFlag = null;
        try {
            updateFlag = updateById(serviceProvider);
            if (!updateFlag) {
                throw new Exception("修改服务商失败！");
            }
        } catch (Exception e) {
            log.error("渠道服务 -> 修改服务商失败！", e);
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "服务商修改失败！或有相同服务商！");
        }
        return ResponseWrap.<Boolean>instance().wrap(updateFlag, "修改服务商成功！");
    }


    @Override
    public ResponseWrap<Boolean> delByIds(List<Integer> serviceProviderIds) {
        //先检查服务商下面是否有渠道，如果有，则不允许删除该服务商
        List<Region> regions = regionService.getRegionByServiceProviderId(new GetRegionByServiceProviderDTO(serviceProviderIds));
        if (null != regions && regions.size() > 0) {
            log.info("渠道服务 -> 删除服务商错误，该服务商下有绑定渠道！渠道为：{}", JSONObject.toJSONString(regions));
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "删除服务商错误，该服务商有渠道存在！");
        }

        Boolean removeResult;
        try {
            if (serviceProviderIds.size() > 1) {
                //批量删除
                removeResult = this.removeByIds(serviceProviderIds);
            } else {
                //单个删除
                removeResult = this.removeById(serviceProviderIds.get(0));
            }
            if (!removeResult) {
                throw new Exception("删除服务商错误！");
            }
        } catch (Exception e) {
            log.info("渠道服务 -> 删除服务商错误!", e);
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "服务商删除失败！");
        }
        return ResponseWrap.<Boolean>instance().wrap(removeResult, "删除服务商成功！");
    }


    @Override
    public ResponseWrap<PageVo<ServiceProvider>> findPage(ServiceProviderPageDTO pageDTO) {
        IPage<ServiceProvider> page = page(new Page<>(pageDTO.getPageNum(), pageDTO.getPageSize()),
                Wrappers.<ServiceProvider>lambdaQuery()
                        .like(StringUtils.isNotBlank(pageDTO.getName()), ServiceProvider::getName, pageDTO.getName())
                        .orderByDesc(ServiceProvider::getId)
        );
        return ResponseWrap.<ServiceProvider>instance().coverToPage(page, "获取服务商分页数据成功！");
    }

    @SneakyThrows
    @Override
    public ResponseWrap<ServiceProviderVO> getProviderByRegionId(GetRegionDTO dto) {
        Region region = regionService.getById(dto.getRegionId());
        if (null == region) {
            throw new NotFoundException("未找到该渠道！");
        }

        ServiceProvider serviceProvider = getById(region.getServiceProviderId());

        if (null == serviceProvider) {
            throw new NotFoundException("未找到供应商信息！");
        }

        return ResponseWrap.<ServiceProviderVO>instance().wrap(
                JSONObject.parseObject(JSONObject.toJSONString(serviceProvider), ServiceProviderVO.class)
                , "获取供应商信息成功！"
        );
    }

    @Override
    public ResponseWrap getProviderById(GetServiceProviderDTO dto) {
        ServiceProvider serviceProvider = this.getById(dto.getId());
        return ResponseWrap.instance().wrap(serviceProvider, "获取成功");
    }

    @SneakyThrows
    @Override
    public ResponseWrap<ProviderVO> getProviderByRegionIdAndCode(GetProviderDTO dto) {
        Region region = regionService.getById(dto.getRegionId());
        if (null == region) {
            throw new NotFoundException("未找到该渠道！");
        }
        ServiceProvider serviceProvider = getById(region.getServiceProviderId());
        if (null == serviceProvider) {
            throw new NotFoundException("未找到默认供应商信息！");
        }

        ServiceProviderVO serviceProviderVO = JSONObject.parseObject(JSONObject.toJSONString(serviceProvider), ServiceProviderVO.class);
        serviceProviderVO.setRegionId(region.getId());
        ServiceProviderVO suggestProviderVO = null;
        if (StringUtils.isNotBlank(dto.getCountryCode())) {
            ServiceProvider suggestProvider = countryProviderService.getProviderIdByCountryShortName(dto.getCountryCode());
            if(null != suggestProvider){
                suggestProviderVO = new ServiceProviderVO();
                BeanUtils.copyProperties(suggestProvider, suggestProviderVO);
                suggestProviderVO.setRegionId(region.getId());
            }
        }
        ProviderVO result = new ProviderVO();
        result.setDefaultServiceProvider(serviceProviderVO);
        result.setSuggestServiceProvider(suggestProviderVO);
        return ResponseWrap.<ProviderVO>instance().wrap(result, "获取供应商信息成功！");
    }

    @Override
    public List<ServiceProvider> findList(List<Integer> providerListIds) {
        List<ServiceProvider> result = new ArrayList<>();
        if (providerListIds.size() > 1) {
            //批量查询
            result = list(Wrappers.<ServiceProvider>lambdaQuery().in(ServiceProvider::getId, providerListIds).orderByDesc(ServiceProvider::getId));
        } else {
            //单个查询
            ServiceProvider region = getById(providerListIds.get(0));
            result.add(region);
        }
        return result;
    }
}
