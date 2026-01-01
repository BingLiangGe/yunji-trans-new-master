package cn.acheng1314.device.service.impl;

import cn.acheng1314.device.dto.DeviceServeOrAbilityPageDTO;
import cn.acheng1314.device.entity.DeviceAbility;
import cn.acheng1314.device.mapper.DeviceAblityMapper;
import cn.acheng1314.device.service.IDeviceAbilityService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service("deviceAbilityService")
@Slf4j
public class DeviceAbilityServiceImpl extends ServiceImpl<DeviceAblityMapper, DeviceAbility> implements IDeviceAbilityService {


    @Override
    public IPage<DeviceAbility> getDeviceServicePage(DeviceServeOrAbilityPageDTO dto) {
        //分页查询条件构造
        Page<DeviceAbility> selectPage = new Page<>(dto.getPageNum(), dto.getPageSize());

        //分页查询
        return this.page(selectPage, Wrappers.<DeviceAbility>lambdaQuery()
                .eq(null != dto.getState(), DeviceAbility::getState, dto.getState())
                .eq(null != dto.getServiceName(), DeviceAbility::getAbilityName, dto.getServiceName()));
    }
}
