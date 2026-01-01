package cn.acheng1314.operator.service.impl;

import cn.acheng1314.operator.entity.DeviceResource;
import cn.acheng1314.operator.mapper.DeviceResourceMapper;
import cn.acheng1314.operator.service.IDeviceResourceService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(rollbackFor = Exception.class)
public class DeviceResourceServiceImpl extends ServiceImpl<DeviceResourceMapper, DeviceResource> implements IDeviceResourceService {

    @Override
    public DeviceResource getDeviceResourceByActivityId(Long activityId) {
        return this.getOne(Wrappers.<DeviceResource>lambdaQuery()
                .eq(DeviceResource::getActivityId, activityId)
        );
    }

    @Override
    public List<DeviceResource> getDeviceResourceByActivityIdList(List<Long> activityIdList) {
        return this.list(Wrappers.<DeviceResource>lambdaQuery()
                .in(DeviceResource::getActivityId, activityIdList)
        );
    }

    @Override
    public List<DeviceResource> getExpireCouponList() {
        return this.list(Wrappers.<DeviceResource>lambdaQuery()
                .eq(DeviceResource::getIsExpire, Boolean.FALSE)
                .le(DeviceResource::getEndTime, LocalDateTime.now())
        );
    }
}
