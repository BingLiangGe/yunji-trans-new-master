package cn.acheng1314.device.service.impl;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.CloudManagerComponentQueryDTO;
import cn.acheng1314.device.dto.DeviceServicePageDTO;
import cn.acheng1314.device.entity.*;
import cn.acheng1314.device.enums.AppSystemCodeEnum;
import cn.acheng1314.device.enums.ComponentType;
import cn.acheng1314.device.mapper.CloudManagerComponentMapper;
import cn.acheng1314.device.service.*;
import cn.acheng1314.device.vo.CloudManagerComponentServiceVO;
import cn.acheng1314.device.vo.CloudManagerComponentVO;
import cn.acheng1314.region.dto.GetRegionDTO;
import cn.acheng1314.region.entity.Region;
import cn.acheng1314.region.feign.RemoteRegionApi;
import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service("cloudManagerComponentService")
public class CloudManagerComponentServiceImpl extends ServiceImpl<CloudManagerComponentMapper, CloudManagerComponent> implements ICloudManagerComponentService {

    @Autowired
    private IDeviceService deviceService;

    @Autowired
    private IDeviceTypeService deviceTypeService;

    @Autowired
    private RemoteRegionApi remoteRegionApi;

    @Autowired
    private IDeviceAbilityService deviceAbilityService;

    @Autowired
    private IDeviceServeService deviceServeService;

    @Override
    public ResponseWrap<List<CloudManagerComponentVO>> queryList(CloudManagerComponentQueryDTO dto) {
        Device device = deviceService.getOne(Wrappers.<Device>lambdaQuery().eq(Device::getTag, dto.getDeviceTag()));
        List<CloudManagerComponent> list;
        if (null == device) {
            List<String> names = AppSystemCodeEnum.getNames();
            list = this.list(Wrappers.<CloudManagerComponent>lambdaQuery()
                    .in(CloudManagerComponent::getRoutTag, names)
                    .eq(CloudManagerComponent::getType, ComponentType.DEVICE_FUNCTION.getKey())
                    .groupBy(CloudManagerComponent::getRoutTag));
        }else {
            list = this.list(Wrappers.<CloudManagerComponent>lambdaQuery()
                    .eq(CloudManagerComponent::getRegionId, device.getRegionId())
                    .eq(CloudManagerComponent::getDeviceTypeId, device.getDeviceTypeId())
            );
        }
        List<CloudManagerComponentVO> result = new ArrayList<CloudManagerComponentVO>();
        CloudManagerComponentVO cloudManagerComponentVO;
        for (CloudManagerComponent cloudManagerComponent : list) {
            cloudManagerComponentVO = JSONObject.parseObject(JSONObject.toJSONString(cloudManagerComponent), CloudManagerComponentVO.class);
            result.add(cloudManagerComponentVO);
        }
        return ResponseWrap.<CloudManagerComponentVO>instance().list(result);
    }

    @Override
    public Page<CloudManagerComponentServiceVO> getDeviceServicePage(DeviceServicePageDTO dto) {
        //分页查询条件构造
        Page<CloudManagerComponent> selectPage = new Page<>(dto.getPageNum(), dto.getPageSize());

        //分页查询
        IPage<CloudManagerComponent> resultPage = this.page(selectPage, Wrappers.<CloudManagerComponent>lambdaQuery()
                .eq(null != dto.getRegionId(), CloudManagerComponent::getRegionId, dto.getRegionId())
                .eq(null != dto.getDeviceTypeId(), CloudManagerComponent::getDeviceTypeId, dto.getDeviceTypeId())
                .apply(StringUtils.isNotEmpty(dto.getDeviceService()), "find_in_set({0}, service_ids)", dto.getDeviceService())
                .apply(StringUtils.isNotEmpty(dto.getDeviceAbility()), "find_in_set({0}, ability_ids)", dto.getDeviceAbility()));

        List<CloudManagerComponentServiceVO> records = resultPage.getRecords()
                .stream()
                .map(this::getServiceInfo)
                .collect(Collectors.toList());
        Page<CloudManagerComponentServiceVO> page = new Page<>();
        page.setRecords(records);
        page.setTotal(resultPage.getTotal());
        page.setCurrent(resultPage.getCurrent());
        page.setPages(resultPage.getPages());
        page.setSize(resultPage.getSize());
        return page;
    }

    private CloudManagerComponentServiceVO getServiceInfo(CloudManagerComponent c) {
        CloudManagerComponentServiceVO vo = new CloudManagerComponentServiceVO();
        BeanUtil.copyProperties(c, vo);
        if (null != c.getDeviceTypeId()) {
            DeviceType one = deviceTypeService.getOne(Wrappers.<DeviceType>lambdaQuery().
                    eq(null != c.getDeviceTypeId(), DeviceType::getId, c.getDeviceTypeId()));
            if (null != one)
                vo.setDeviceType(one.getName());
        }
        Region data = remoteRegionApi.getRegion(GetRegionDTO.builder().regionId(c.getRegionId()).build()).getData();
        if (null != data) {
            vo.setRegion(data.getName());
        }
        //设备服务
        if (StringUtils.isNotEmpty(c.getServiceIds())) {
            vo.setServiceName(deviceServeService.list(Wrappers.<DeviceServe>lambdaQuery()
                    .in(DeviceServe::getId, c.getServiceIds()))
                    .stream().map(DeviceServe::getServiceName).collect(Collectors.joining(",")));
        }
        //设备能力
        if (StringUtils.isNotEmpty(c.getAbilityIds())) {
            vo.setAbilityName(deviceAbilityService.list(Wrappers.<DeviceAbility>lambdaQuery()
                    .in(DeviceAbility::getId, c.getAbilityIds()))
                    .stream().map(DeviceAbility::getAbilityName).collect(Collectors.joining(",")));
        }
        return vo;
    }
}
