package cn.acheng1314.device.service.impl;

import cn.acheng1314.device.dto.DeviceServeOrAbilityPageDTO;
import cn.acheng1314.device.entity.DeviceServe;
import cn.acheng1314.device.mapper.DeviceServeMapper;
import cn.acheng1314.device.service.IDeviceServeService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service("deviceServeService")
@Slf4j
public class DeviceServeServiceImpl extends ServiceImpl<DeviceServeMapper, DeviceServe> implements IDeviceServeService {


    @Override
    public IPage<DeviceServe> getDeviceServicePage(DeviceServeOrAbilityPageDTO dto) {
        //分页查询条件构造
        Page<DeviceServe> selectPage = new Page<>(dto.getPageNum(), dto.getPageSize());

        //分页查询
        return this.page(selectPage, Wrappers.<DeviceServe>lambdaQuery()
                .eq(null != dto.getState(), DeviceServe::getState, dto.getState())
                .eq(null != dto.getServiceName(), DeviceServe::getServiceName, dto.getServiceName()));
    }
}
